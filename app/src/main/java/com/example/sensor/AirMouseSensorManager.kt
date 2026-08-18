package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.model.GyroMode
import com.example.model.LiveSensorData
import com.example.model.MouseConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.pow
import kotlin.math.sqrt

class AirMouseSensorManager(
    context: Context,
    private val onPointerDelta: (dx: Float, dy: Float) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val gyroscope = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val _liveData = MutableStateFlow(LiveSensorData())
    val liveData = _liveData.asStateFlow()

    private var currentConfig = MouseConfig()
    private var isClutchHeld = false
    private var isToggleActive = false

    // Filter & Smoothing State
    private var smoothedDx = 0f
    private var smoothedDy = 0f

    // Stationary Bias Calibration (Zeroing)
    private var biasGyroX = 0f
    private var biasGyroY = 0f
    private var biasGyroZ = 0f
    private var calibrationSamples = 0
    private var isCalibrating = false
    private var calibSumX = 0f
    private var calibSumY = 0f
    private var calibSumZ = 0f

    // Attitude / Pitch / Roll
    private var currentPitch = 0f
    private var currentRoll = 0f

    private var isRunning = false

    fun updateConfig(config: MouseConfig) {
        currentConfig = config
    }

    fun setClutch(pressed: Boolean) {
        isClutchHeld = pressed
        _liveData.value = _liveData.value.copy(isClutchActive = isPointerActive())
    }

    fun togglePointer() {
        isToggleActive = !isToggleActive
        _liveData.value = _liveData.value.copy(isClutchActive = isPointerActive())
    }

    fun isPointerActive(): Boolean {
        return when (currentConfig.gyroMode) {
            GyroMode.HOLD_CLUTCH -> isClutchHeld
            GyroMode.TOGGLE_LOCK -> isToggleActive
            GyroMode.ALWAYS_ON -> true
        }
    }

    fun startZeroCalibration() {
        isCalibrating = true
        calibrationSamples = 0
        calibSumX = 0f
        calibSumY = 0f
        calibSumZ = 0f
    }

    fun start() {
        if (isRunning) return
        isRunning = true
        gyroscope?.let {
            // SENSOR_DELAY_GAME provides ~50Hz-100Hz smooth updates
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        accelerometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        if (!isRunning) return
        isRunning = false
        sensorManager?.unregisterListener(this)
        smoothedDx = 0f
        smoothedDy = 0f
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> handleGyroscope(event.values)
            Sensor.TYPE_ACCELEROMETER -> handleAccelerometer(event.values)
        }
    }

    private fun handleAccelerometer(values: FloatArray) {
        val ax = values[0]
        val ay = values[1]
        val az = values[2]

        // Pitch & Roll in degrees
        val pitch = (atan2(ay.toDouble(), sqrt((ax * ax + az * az).toDouble())) * (180.0 / Math.PI)).toFloat()
        val roll = (atan2(-ax.toDouble(), az.toDouble()) * (180.0 / Math.PI)).toFloat()

        currentPitch = pitch
        currentRoll = roll

        _liveData.value = _liveData.value.copy(
            accelX = ax,
            accelY = ay,
            accelZ = az,
            pitchDeg = pitch,
            rollDeg = roll
        )
    }

    private fun handleGyroscope(values: FloatArray) {
        val rawX = values[0]
        val rawY = values[1]
        val rawZ = values[2]

        // Calibration phase
        if (isCalibrating) {
            calibSumX += rawX
            calibSumY += rawY
            calibSumZ += rawZ
            calibrationSamples++
            if (calibrationSamples >= 60) {
                biasGyroX = calibSumX / calibrationSamples
                biasGyroY = calibSumY / calibrationSamples
                biasGyroZ = calibSumZ / calibrationSamples
                isCalibrating = false
            }
            return
        }

        // Subtract calibrated bias
        val adjX = rawX - biasGyroX
        val adjY = rawY - biasGyroY
        val adjZ = rawZ - biasGyroZ

        // In portrait mode:
        // Tilting phone up/down rotates around device X-axis -> changes cursor Y.
        // Yawing phone left/right rotates around device Z-axis (or Y-axis if held flat) -> changes cursor X.
        // We blend Z and Y based on pitch angle for fluid 3D mouse behavior!
        val radYFactor = abs(currentPitch) / 90f
        val rawDeltaX = -((1f - radYFactor) * adjZ + radYFactor * adjY)
        val rawDeltaY = -adjX

        // Apply Deadzone
        val deadzone = currentConfig.deadzone
        val deadzonedX = if (abs(rawDeltaX) < deadzone) 0f else (rawDeltaX - Math.signum(rawDeltaX) * deadzone)
        val deadzonedY = if (abs(rawDeltaY) < deadzone) 0f else (rawDeltaY - Math.signum(rawDeltaY) * deadzone)

        // Exponential Smoothing Filter
        val alpha = currentConfig.smoothingFactor.coerceIn(0.05f, 0.95f)
        smoothedDx = alpha * deadzonedX + (1f - alpha) * smoothedDx
        smoothedDy = alpha * deadzonedY + (1f - alpha) * smoothedDy

        // Calculate velocity magnitude for dynamic acceleration curve
        val speed = sqrt(smoothedDx * smoothedDx + smoothedDy * smoothedDy)
        val accelMultiplier = if (currentConfig.mouseAcceleration) {
            1.0f + (speed * 0.45f).coerceAtMost(3.5f)
        } else {
            1.0f
        }

        // Sensitivity scaling (multiplier adjusted for screen pixels per tick)
        val baseScale = 45f * currentConfig.gyroSensitivity * accelMultiplier
        var finalDx = smoothedDx * baseScale
        var finalDy = smoothedDy * baseScale

        if (currentConfig.invertX) finalDx = -finalDx
        if (currentConfig.invertY) finalDy = -finalDy

        val pointerActive = isPointerActive()

        if (pointerActive && (abs(finalDx) > 0.05f || abs(finalDy) > 0.05f)) {
            onPointerDelta(finalDx, finalDy)
        }

        _liveData.value = _liveData.value.copy(
            gyroX = adjX,
            gyroY = adjY,
            gyroZ = adjZ,
            isClutchActive = pointerActive,
            deltaSentX = if (pointerActive) finalDx else 0f,
            deltaSentY = if (pointerActive) finalDy else 0f
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op
    }
}
