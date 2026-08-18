package com.example.server

object WaylandServerScript {

    const val ARCH_PACKAGE_INSTALL = "sudo pacman -S python-evdev ydotool"
    const val UINPUT_SETUP_CMD = "sudo usermod -aG input \$USER && sudo modprobe uinput"
    const val RUN_SERVER_CMD = "python3 arch_wayland_mouse_server.py"

    val PYTHON_SERVER_SCRIPT = """
#!/usr/bin/env python3
# ==============================================================================
#  ARCH LINUX WAYLAND AIR MOUSE & TRACKPAD SERVER (UDP / uinput / ydotool)
# ==============================================================================
#  Requisitos en Arch Linux:
#    sudo pacman -S python-evdev ydotool
#    sudo usermod -aG input ${'$'}USER && sudo modprobe uinput
#
#  Uso:
#    python3 arch_wayland_mouse_server.py [--port 8888]
# ==============================================================================

import socket
import sys
import time
import subprocess
import os
import argparse

# Backend de emulación de entrada (evdev uinput es el estándar #1 en Wayland)
BACKEND = "none"
uinput_device = None
ydotool_available = False

try:
    import evdev
    from evdev import UInput, ecodes as e

    cap = {
        e.EV_REL: [e.REL_X, e.REL_Y, e.REL_WHEEL, e.REL_HWHEEL],
        e.EV_KEY: [
            e.BTN_LEFT, e.BTN_RIGHT, e.BTN_MIDDLE, e.BTN_SIDE, e.BTN_EXTRA,
            e.KEY_LEFTMETA, e.KEY_RIGHTMETA, e.KEY_ENTER, e.KEY_ESC, e.KEY_BACKSPACE,
            e.KEY_TAB, e.KEY_SPACE, e.KEY_UP, e.KEY_DOWN, e.KEY_LEFT, e.KEY_RIGHT,
            e.KEY_LEFTCTRL, e.KEY_LEFTALT, e.KEY_LEFTSHIFT, e.KEY_Q, e.KEY_W,
            e.KEY_VOLUMEUP, e.KEY_VOLUMEDOWN, e.KEY_MUTE, e.KEY_PLAYPAUSE,
            e.KEY_NEXTSONG, e.KEY_PREVIOUSSONG, e.KEY_SYSRQ, e.KEY_F5, e.KEY_F11
        ]
    }
    # Añadir teclas del teclado estándar
    for k in range(e.KEY_ESC, e.KEY_MEDIA):
        if k not in cap[e.EV_KEY]:
            cap[e.EV_KEY].append(k)

    uinput_device = UInput(cap, name="Arch-Wayland-Air-Mouse", version=0x3)
    BACKEND = "evdev"
    print("✅ [OK] Dispositivo virtual uinput 'Arch-Wayland-Air-Mouse' creado exitosamente (Wayland Native).")
except Exception as ex:
    print(f"⚠️ [AVISO] evdev uinput no disponible ({ex}). Verificando ydotool...")
    if subprocess.run(["which", "ydotool"], stdout=subprocess.PIPE, stderr=subprocess.PIPE).returncode == 0:
        ydotool_available = True
        BACKEND = "ydotool"
        print("✅ [OK] Backend ydotool activo.")
    else:
        print("❌ [ERROR] No se pudo inicializar uinput ni ydotool.")
        print("   Por favor ejecuta en Arch Linux:")
        print("   sudo pacman -S python-evdev ydotool")
        print("   sudo usermod -aG input ${'$'}USER && sudo modprobe uinput")

KEY_MAP = {
    "SUPER": e.KEY_LEFTMETA if BACKEND == "evdev" else 125,
    "ENTER": e.KEY_ENTER if BACKEND == "evdev" else 28,
    "ESC": e.KEY_ESC if BACKEND == "evdev" else 1,
    "BACKSPACE": e.KEY_BACKSPACE if BACKEND == "evdev" else 14,
    "TAB": e.KEY_TAB if BACKEND == "evdev" else 15,
    "SPACE": e.KEY_SPACE if BACKEND == "evdev" else 57,
    "UP": e.KEY_UP if BACKEND == "evdev" else 103,
    "DOWN": e.KEY_DOWN if BACKEND == "evdev" else 108,
    "LEFT": e.KEY_LEFT if BACKEND == "evdev" else 105,
    "RIGHT": e.KEY_RIGHT if BACKEND == "evdev" else 106,
    "CTRL": e.KEY_LEFTCTRL if BACKEND == "evdev" else 29,
    "ALT": e.KEY_LEFTALT if BACKEND == "evdev" else 56,
    "SHIFT": e.KEY_LEFTSHIFT if BACKEND == "evdev" else 42,
    "VOL_UP": e.KEY_VOLUMEUP if BACKEND == "evdev" else 115,
    "VOL_DOWN": e.KEY_VOLUMEDOWN if BACKEND == "evdev" else 114,
    "VOL_MUTE": e.KEY_MUTE if BACKEND == "evdev" else 113,
    "PLAY_PAUSE": e.KEY_PLAYPAUSE if BACKEND == "evdev" else 164,
    "NEXT": e.KEY_NEXTSONG if BACKEND == "evdev" else 163,
    "PREV": e.KEY_PREVIOUSSONG if BACKEND == "evdev" else 165,
    "SCREENSHOT": e.KEY_SYSRQ if BACKEND == "evdev" else 99,
}

def move_mouse(dx, dy):
    idx = int(round(dx))
    idy = int(round(dy))
    if idx == 0 and idy == 0:
        return
    if BACKEND == "evdev" and uinput_device:
        uinput_device.write(e.EV_REL, e.REL_X, idx)
        uinput_device.write(e.EV_REL, e.REL_Y, idy)
        uinput_device.syn()
    elif BACKEND == "ydotool":
        subprocess.run(["ydotool", "mousemove", "--", str(idx), str(idy)], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)

def mouse_button(btn_code, state):
    if BACKEND == "evdev" and uinput_device:
        code = e.BTN_LEFT if btn_code == 1 else (e.BTN_MIDDLE if btn_code == 2 else e.BTN_RIGHT)
        if state == 2: # Click
            uinput_device.write(e.EV_KEY, code, 1)
            uinput_device.syn()
            time.sleep(0.01)
            uinput_device.write(e.EV_KEY, code, 0)
            uinput_device.syn()
        else:
            uinput_device.write(e.EV_KEY, code, 1 if state == 1 else 0)
            uinput_device.syn()
    elif BACKEND == "ydotool":
        btn_flag = "0x110" if btn_code == 1 else ("0x112" if btn_code == 2 else "0x111")
        if state == 2:
            subprocess.run(["ydotool", "click", btn_flag], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        elif state == 1:
            subprocess.run(["ydotool", "click", f"{btn_flag}:1"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        else:
            subprocess.run(["ydotool", "click", f"{btn_flag}:0"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)

def scroll_wheel(dx, dy):
    if BACKEND == "evdev" and uinput_device:
        if dy != 0:
            uinput_device.write(e.EV_REL, e.REL_WHEEL, int(round(dy)))
        if dx != 0:
            uinput_device.write(e.EV_REL, e.REL_HWHEEL, int(round(dx)))
        uinput_device.syn()
    elif BACKEND == "ydotool":
        steps = int(round(dy))
        if steps != 0:
            subprocess.run(["ydotool", "click", "0x113" if steps < 0 else "0x114"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)

def trigger_key(key_str, state=2):
    if BACKEND == "evdev" and uinput_device:
        code = KEY_MAP.get(key_str.upper())
        if code:
            if state == 2:
                uinput_device.write(e.EV_KEY, code, 1)
                uinput_device.syn()
                time.sleep(0.015)
                uinput_device.write(e.EV_KEY, code, 0)
                uinput_device.syn()
            else:
                uinput_device.write(e.EV_KEY, code, 1 if state == 1 else 0)
                uinput_device.syn()
    elif BACKEND == "ydotool":
        # ydotool key combo
        pass

def type_text(text):
    if BACKEND == "ydotool":
        subprocess.run(["ydotool", "type", "--", text], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    elif BACKEND == "evdev" and uinput_device:
        # Fallback to wtype or ydotool if installed, or direct evdev
        try:
            subprocess.run(["wtype", text], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        except:
            pass

def execute_command(cmd):
    if cmd == "ROFI":
        # Launch rofi / wofi / fuzzel / tofi / hyprlauncher
        subprocess.Popen(["sh", "-c", "rofi -show drun || wofi --show drun || fuzzel || tofi-drun || bemenu-run || walker"])
    elif cmd == "TERMINAL":
        subprocess.Popen(["sh", "-c", "kitty || alacritty || foot || wezterm || gnome-terminal || konsole"])
    elif cmd == "CLOSE_WINDOW":
        trigger_key("ALT", 1)
        trigger_key("F4", 2)
        trigger_key("ALT", 0)
    elif cmd == "SUPER_Q":
        if BACKEND == "evdev" and uinput_device:
            uinput_device.write(e.EV_KEY, e.KEY_LEFTMETA, 1)
            uinput_device.write(e.EV_KEY, e.KEY_Q, 1)
            uinput_device.syn()
            time.sleep(0.02)
            uinput_device.write(e.EV_KEY, e.KEY_Q, 0)
            uinput_device.write(e.EV_KEY, e.KEY_LEFTMETA, 0)
            uinput_device.syn()
    elif cmd == "SCREENSHOT":
        subprocess.Popen(["sh", "-c", "grim -g \"${'$'}(slurp)\" - | wl-copy || hyprshot -m region || spectacle -r || grimblast copy area"])
    elif cmd.startswith("WORKSPACE:"):
        ws = cmd.split(":")[1]
        subprocess.Popen(["sh", "-c", f"hyprctl dispatch workspace {ws} || swaymsg workspace {ws}"])
    elif cmd == "VOL_UP":
        subprocess.Popen(["sh", "-c", "wpctl set-volume @DEFAULT_AUDIO_SINK@ 5%+ || pactl set-sink-volume @DEFAULT_SINK@ +5%"])
    elif cmd == "VOL_DOWN":
        subprocess.Popen(["sh", "-c", "wpctl set-volume @DEFAULT_AUDIO_SINK@ 5%- || pactl set-sink-volume @DEFAULT_SINK@ -5%"])
    elif cmd == "VOL_MUTE":
        subprocess.Popen(["sh", "-c", "wpctl set-mute @DEFAULT_AUDIO_SINK@ toggle || pactl set-sink-mute @DEFAULT_SINK@ toggle"])
    elif cmd == "MEDIA_PLAY":
        subprocess.Popen(["playerctl", "play-pause"])
    elif cmd == "MEDIA_NEXT":
        subprocess.Popen(["playerctl", "next"])
    elif cmd == "MEDIA_PREV":
        subprocess.Popen(["playerctl", "previous"])

def main():
    parser = argparse.ArgumentParser(description="Arch Linux Wayland Mouse UDP Server")
    parser.add_argument("--port", type=int, default=8888, help="Puerto UDP (default: 8888)")
    args = parser.parse_args()

    sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    sock.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    sock.bind(("0.0.0.0", args.port))

    # Detect compositor info
    desktop = os.environ.get("XDG_CURRENT_DESKTOP", "Wayland")
    session = os.environ.get("WAYLAND_DISPLAY", "wayland-0")
    hostname = socket.gethostname()

    print("================================================================")
    print(f"🚀 Arch Linux Wayland Air Mouse Server en ejecución")
    print(f"📡 Escuchando en 0.0.0.0:{args.port} (UDP)")
    print(f"🖥️  Host: {hostname} | Entorno: {desktop} ({session})")
    print(f"⚡ Backend de entrada: {BACKEND.upper()}")
    print("================================================================")
    print("📲 Abre la app 'Wayland Air Mouse' en tu Android y conéctate a la IP de esta PC.")

    while True:
        try:
            data, addr = sock.recvfrom(2048)
            msg = data.decode("utf-8", errors="ignore").strip()
            if not msg:
                continue

            # PING -> PONG
            if msg.startswith("PING:"):
                ts = msg.split(":")[1] if ":" in msg else "0"
                sock.sendto(f"PONG:{ts}".encode("utf-8"), addr)
                sock.sendto(f"INFO:{hostname};{desktop}".encode("utf-8"), addr)

            # MOUSE MOVE: M:dx:dy
            elif msg.startswith("M:"):
                parts = msg.split(":")
                if len(parts) >= 3:
                    dx = float(parts[1])
                    dy = float(parts[2])
                    move_mouse(dx, dy)

            # MOUSE BUTTON: B:button:state (1=Left, 2=Middle, 3=Right)
            elif msg.startswith("B:"):
                parts = msg.split(":")
                if len(parts) >= 3:
                    btn = int(parts[1])
                    st = int(parts[2])
                    mouse_button(btn, st)

            # SCROLL: S:dx:dy
            elif msg.startswith("S:"):
                parts = msg.split(":")
                if len(parts) >= 3:
                    dx = float(parts[1])
                    dy = float(parts[2])
                    scroll_wheel(dx, dy)

            # KEY: K:keyname:state
            elif msg.startswith("K:"):
                parts = msg.split(":")
                if len(parts) >= 3:
                    kname = parts[1]
                    kst = int(parts[2])
                    trigger_key(kname, kst)

            # COMMAND: CMD:name
            elif msg.startswith("CMD:"):
                cmd_name = msg[4:]
                execute_command(cmd_name)

            # TEXT: T:string
            elif msg.startswith("T:"):
                txt = msg[2:]
                type_text(txt)

        except KeyboardInterrupt:
            print("\n🛑 Servidor detenido.")
            break
        except Exception as e:
            # Continuar sin crashear
            pass

if __name__ == "__main__":
    main()
""".trimIndent()

    val SYSTEMD_SERVICE = """
[Unit]
Description=Arch Linux Wayland Air Mouse Server
After=network.target

[Service]
Type=simple
ExecStart=/usr/bin/python3 %h/.local/bin/arch_wayland_mouse_server.py
Restart=always
RestartSec=3

[Install]
WantedBy=default.target
""".trimIndent()
}
