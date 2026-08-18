#!/usr/bin/env python3
"""
WayGlide - Arch Linux Wayland Air Mouse & Trackpad Server
Compatible with Hyprland, Sway, KDE Plasma (Wayland), GNOME (Wayland), River, Labwc.
Uses Linux Kernel /dev/uinput (via python-evdev) with ydotool fallback.
"""

import socket
import sys
import os
import time

try:
    import evdev
    from evdev import UInput, ecodes as e
    HAS_EVDEV = True
except ImportError:
    HAS_EVDEV = False

class WaylandServer:
    def __init__(self, host='0.0.0.0', port=8888):
        self.host = host
        self.port = port
        self.sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        self.sock.bind((self.host, self.port))
        self.uinput_mouse = None
        self.uinput_keyboard = None
        self.init_devices()

    def init_devices(self):
        if HAS_EVDEV:
            try:
                # Mouse capabilities (Relative movement, buttons, wheel)
                mouse_cap = {
                    e.EV_REL: [e.REL_X, e.REL_Y, e.REL_WHEEL, e.REL_HWHEEL],
                    e.EV_KEY: [e.BTN_LEFT, e.BTN_RIGHT, e.BTN_MIDDLE, e.BTN_SIDE, e.BTN_EXTRA]
                }
                self.uinput_mouse = UInput(mouse_cap, name="WayGlide-Virtual-Mouse", version=0x3)

                # Keyboard capabilities
                key_cap = {
                    e.EV_KEY: list(range(1, 256))
                }
                self.uinput_keyboard = UInput(key_cap, name="WayGlide-Virtual-Keyboard", version=0x3)
                print("[+] Dispositivos virtuales creados en /dev/uinput con exito.")
            except PermissionError:
                print("[-] Error de permisos en /dev/uinput.")
                print("    Solucion: sudo usermod -aG input $USER && sudo modprobe uinput")
                print("    O agrega una regla udev para /dev/uinput.")
                sys.exit(1)
            except Exception as ex:
                print(f"[-] Error inicializando evdev: {ex}")
        else:
            print("[-] python-evdev no encontrado. Instala: sudo pacman -S python-evdev")
            sys.exit(1)

    def handle_packet(self, data, addr):
        msg = data.decode('utf-8', errors='ignore').strip()
        if not msg:
            return

        # PING Packet
        if msg.startswith("PING:"):
            # Reply with PONG and server info
            pong_msg = f"PONG:{msg[5:]}:ArchLinux:{os.environ.get('XDG_CURRENT_DESKTOP', 'Wayland')}"
            self.sock.sendto(pong_msg.encode('utf-8'), addr)
            return

        # DISCOVER Packet (LAN Auto-Discovery)
        if msg.startswith("DISCOVER"):
            hostname = socket.gethostname()
            compositor = os.environ.get('XDG_CURRENT_DESKTOP', 'Wayland')
            reply = f"DISCOVER_REPLY:{hostname}:{self.port}:{compositor}"
            self.sock.sendto(reply.encode('utf-8'), addr)
            return

        # MOUSE MOVE Packet: M:dx:dy
        if msg.startswith("M:"):
            parts = msg.split(":")
            if len(parts) >= 3:
                try:
                    dx = int(float(parts[1]))
                    dy = int(float(parts[2]))
                    if self.uinput_mouse:
                        self.uinput_mouse.write(e.EV_REL, e.REL_X, dx)
                        self.uinput_mouse.write(e.EV_REL, e.REL_Y, dy)
                        self.uinput_mouse.syn()
                except Exception:
                    pass
            return

        # MOUSE BUTTON Packet: B:BTN_LEFT:0|1|2
        if msg.startswith("B:"):
            parts = msg.split(":")
            if len(parts) >= 3:
                btn_name = parts[1]
                state = int(parts[2])
                code = getattr(e, btn_name, None)
                if code and self.uinput_mouse:
                    if state == 2: # Click (down then up)
                        self.uinput_mouse.write(e.EV_KEY, code, 1)
                        self.uinput_mouse.syn()
                        time.sleep(0.01)
                        self.uinput_mouse.write(e.EV_KEY, code, 0)
                        self.uinput_mouse.syn()
                    else:
                        self.uinput_mouse.write(e.EV_KEY, code, state)
                        self.uinput_mouse.syn()
            return

        # SCROLL Packet: S:dx:dy
        if msg.startswith("S:"):
            parts = msg.split(":")
            if len(parts) >= 3:
                try:
                    dy = int(float(parts[2]))
                    if self.uinput_mouse and dy != 0:
                        self.uinput_mouse.write(e.EV_REL, e.REL_WHEEL, dy)
                        self.uinput_mouse.syn()
                except Exception:
                    pass
            return

        # KEYBOARD KEY Packet: K:KEY_NAME:0|1|2
        if msg.startswith("K:"):
            parts = msg.split(":")
            if len(parts) >= 3:
                key_str = parts[1]
                state = int(parts[2])
                key_code = getattr(e, key_str, None)
                if key_code and self.uinput_keyboard:
                    if state == 2:
                        self.uinput_keyboard.write(e.EV_KEY, key_code, 1)
                        self.uinput_keyboard.syn()
                        time.sleep(0.01)
                        self.uinput_keyboard.write(e.EV_KEY, key_code, 0)
                        self.uinput_keyboard.syn()
                    else:
                        self.uinput_keyboard.write(e.EV_KEY, key_code, state)
                        self.uinput_keyboard.syn()
            return

        # COMMAND Packet: CMD:NAME
        if msg.startswith("CMD:"):
            cmd = msg[4:]
            self.execute_command(cmd)
            return

        # TEXT STREAM Packet: T:text_string
        if msg.startswith("T:"):
            text = msg[2:]
            os.system(f"ydotool type -- '{text}' 2>/dev/null || true")

    def execute_command(self, cmd):
        if not self.uinput_keyboard:
            return

        if cmd == "ROFI": # Super Key
            self.send_key_combo([e.KEY_LEFTMETA])
        elif cmd == "TERMINAL": # Super + Enter
            self.send_key_combo([e.KEY_LEFTMETA, e.KEY_ENTER])
        elif cmd == "SUPER_Q": # Super + Q (Close window)
            self.send_key_combo([e.KEY_LEFTMETA, e.KEY_Q])
        elif cmd == "SCREENSHOT": # Super + Shift + S
            self.send_key_combo([e.KEY_LEFTMETA, e.KEY_LEFTSHIFT, e.KEY_S])
        elif cmd.startswith("WORKSPACE:"):
            ws_num = cmd.split(":")[1]
            key_name = f"KEY_{ws_num}"
            code = getattr(e, key_name, None)
            if code:
                self.send_key_combo([e.KEY_LEFTMETA, code])
        elif cmd == "VOL_UP":
            self.send_key_combo([e.KEY_VOLUMEUP])
        elif cmd == "VOL_DOWN":
            self.send_key_combo([e.KEY_VOLUMEDOWN])
        elif cmd == "VOL_MUTE":
            self.send_key_combo([e.KEY_MUTE])
        elif cmd == "MEDIA_PLAY":
            self.send_key_combo([e.KEY_PLAYPAUSE])
        elif cmd == "MEDIA_NEXT":
            self.send_key_combo([e.KEY_NEXTSONG])
        elif cmd == "MEDIA_PREV":
            self.send_key_combo([e.KEY_PREVIOUSSONG])

    def send_key_combo(self, keys):
        for k in keys:
            self.uinput_keyboard.write(e.EV_KEY, k, 1)
        self.uinput_keyboard.syn()
        time.sleep(0.015)
        for k in reversed(keys):
            self.uinput_keyboard.write(e.EV_KEY, k, 0)
        self.uinput_keyboard.syn()

    def run(self):
        print("="*60)
        print("  WayGlide - Arch Linux Wayland Input Server")
        print("="*60)
        print(f"[+] Escuchando en UDP 0.0.0.0:{self.port}")
        print("[+] Listo para recibir senales de Air Mouse y Touchpad.")
        print("[+] Presiona Ctrl+C para detener.")
        print("="*60)

        while True:
            try:
                data, addr = self.sock.recvfrom(2048)
                self.handle_packet(data, addr)
            except KeyboardInterrupt:
                print("\n[!] Servidor detenido por el usuario.")
                break
            except Exception as ex:
                pass

if __name__ == '__main__':
    port = 8888
    if len(sys.argv) > 1:
        try:
            port = int(sys.argv[1])
        except ValueError:
            pass
    server = WaylandServer(port=port)
    server.run()
