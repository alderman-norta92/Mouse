# WayGlide - Servidor para Arch Linux con Wayland

Este directorio contiene el servidor receptor de entrada UDP para **Arch Linux** con cualquier compositor de **Wayland** (*Hyprland, Sway, KDE Plasma Wayland, GNOME Wayland, River, Labwc*).

---

## ⚡ Instalación Automática (Recomendada)

En tu terminal de Arch Linux:

```bash
chmod +x server/install_arch.sh
./server/install_arch.sh
```

El script se encarga de:
1. Instalar `python-evdev` y `ydotool` mediante `pacman`.
2. Asignar tu usuario al grupo `input` y habilitar `/dev/uinput`.
3. Iniciar y habilitar el servicio de fondo con `systemd --user`.
4. Mostrarte tu dirección IP local.

---

## 🛠️ Instalación Manual Paso a Paso

### 1. Instalar dependencias
```bash
sudo pacman -S python-evdev ydotool
```

### 2. Permisos para emulación de mouse/teclado sin root
```bash
sudo usermod -aG input $USER
sudo modprobe uinput
echo 'KERNEL=="uinput", GROUP="input", MODE="0660", OPTIONS+="static_node=uinput"' | sudo tee /etc/udev/rules.d/99-uinput.rules
sudo udevadm control --reload-rules && sudo udevadm trigger
```
*(Es posible que necesites cerrar sesión y volver a entrar si acabas de agregar el grupo `input`)*.

### 3. Ejecutar el servidor manualmente
```bash
python3 arch_wayland_mouse_server.py
```

### 4. Abrir puerto en el Firewall (si tienes `ufw` o `firewalld`)
- **ufw**: `sudo ufw allow 8888/udp`
- **firewalld**: `sudo firewall-cmd --add-port=8888/udp --permanent && sudo firewall-cmd --reload`

---

## 📱 Conexión desde el Celular
1. Conecta tu teléfono Android a la misma red Wi-Fi que tu PC.
2. Abre la app **WayGlide**.
3. En la pestaña **HOST**, pulsa **Escanear Red** o ingresa la IP de tu Arch Linux y pulsa **Conectar**.
