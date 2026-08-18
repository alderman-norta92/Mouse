package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConnectionStatus
import com.example.ui.components.AirMouseIcon
import com.example.ui.components.ArchLinuxLogo
import com.example.ui.components.StatusBadge
import com.example.ui.components.TrackpadIcon
import com.example.ui.components.WaylandLogo
import com.example.ui.screens.AirMouseScreen
import com.example.ui.screens.ServerSetupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShortcutsScreen
import com.example.ui.screens.TrackpadScreen
import com.example.ui.theme.ArchBlue
import com.example.ui.theme.ArchCyan
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.BackgroundSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaylandGold
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: MainViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val pingMs by viewModel.lastPingMs.collectAsState()
    val config by viewModel.config.collectAsState()

    val navItems = listOf(
        NavigationItem("Air Mouse", 0, Icons.Default.Mouse, "nav_air_mouse"),
        NavigationItem("Trackpad", 1, Icons.Default.TouchApp, "nav_trackpad"),
        NavigationItem("Atajos", 2, Icons.Default.Keyboard, "nav_shortcuts"),
        NavigationItem("Servidor", 3, Icons.Default.Lan, "nav_server"),
        NavigationItem("Ajustes", 4, Icons.Default.Tune, "nav_settings")
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        containerColor = BackgroundDark,
        topBar = {
            // Cyber Top Bar with Arch Linux & Wayland Status
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0C1322), Color(0xFF070B14))
                        )
                    )
                    .statusBarsPadding()
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(listOf(ArchCyan.copy(alpha = 0.3f), Color.Transparent, NeonViolet.copy(alpha = 0.3f))),
                        shape = androidx.compose.ui.graphics.RectangleShape
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo and Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ArchLinuxLogo(size = 26.dp)
                        WaylandLogo(size = 22.dp)
                        Column {
                            Text(
                                text = "ARCH WAYLAND",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "AIR MOUSE & TOUCHPAD",
                                color = ArchCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Connection Badge & Quick Connect Indicator
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusBadge(
                            label = when (connectionStatus) {
                                ConnectionStatus.CONNECTED -> if (pingMs >= 0) "${pingMs}ms" else "ONLINE"
                                ConnectionStatus.CONNECTING -> "..."
                                ConnectionStatus.ERROR -> "OFFLINE"
                                ConnectionStatus.DISCONNECTED -> "DESCONECTADO"
                            },
                            color = when (connectionStatus) {
                                ConnectionStatus.CONNECTED -> NeonEmerald
                                ConnectionStatus.CONNECTING -> NeonViolet
                                ConnectionStatus.ERROR -> NeonCoral
                                ConnectionStatus.DISCONNECTED -> TextMuted
                            },
                            modifier = Modifier.clickable {
                                viewModel.setTab(3) // Jump to server tab
                            }
                        )
                    }
                }
            }
        },
        bottomBar = {
            // Cyber Glass Navigation Bar
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF090F1C))
                    .border(1.dp, GlassBorder.copy(alpha = 0.3f))
                    .navigationBarsPadding(),
                containerColor = Color(0xFF090F1C),
                contentColor = TextPrimary
            ) {
                navItems.forEach { item ->
                    val isSelected = currentTab == item.index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.setTab(item.index) },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (isSelected) ArchCyan else TextMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                color = if (isSelected) ArchCyan else TextMuted,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ArchCyan,
                            unselectedIconColor = TextMuted,
                            indicatorColor = Color(0xFF00384D)
                        ),
                        modifier = Modifier.testTag(item.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundDark)
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "screen_transition"
            ) { targetIndex ->
                when (targetIndex) {
                    0 -> AirMouseScreen(viewModel = viewModel)
                    1 -> TrackpadScreen(viewModel = viewModel)
                    2 -> ShortcutsScreen(viewModel = viewModel)
                    3 -> ServerSetupScreen(viewModel = viewModel)
                    4 -> SettingsScreen(viewModel = viewModel)
                    else -> AirMouseScreen(viewModel = viewModel)
                }
            }
        }
    }
}

data class NavigationItem(
    val label: String,
    val index: Int,
    val icon: ImageVector,
    val testTag: String
)
