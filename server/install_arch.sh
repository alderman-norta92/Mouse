#!/bin/bash
# ==============================================================================
# WayGlide - Script de Instalación y Configuración para Arch Linux (Wayland)
# ==============================================================================

set -e

echo "🚀 Iniciando configuración de WayGlide en Arch Linux..."

# 1. Instalar dependencias con pacman
echo "📦 Instalando python-evdev y ydotool..."
sudo pacman -S --needed python-evdev ydotool

# 2. Configurar permisos de kernel uinput para tu usuario
echo "🔑 Configurando permisos de /dev/uinput..."
sudo usermod -aG input "$USER"

# Cargar módulo uinput si no está cargado
sudo modprobe uinput

# Asegurar regla udev para acceso sin root
if [ ! -f /etc/udev/rules.d/99-uinput.rules ]; then
    echo 'KERNEL=="uinput", GROUP="input", MODE="0660", OPTIONS+="static_node=uinput"' | sudo tee /etc/udev/rules.d/99-uinput.rules
    sudo udevadm control --reload-rules
    sudo udevadm trigger
fi

# 3. Copiar script de servidor a ~/.config/wayglide/
INSTALL_DIR="$HOME/.config/wayglide"
mkdir -p "$INSTALL_DIR"
cp "$(dirname "$0")/arch_wayland_mouse_server.py" "$INSTALL_DIR/"
chmod +x "$INSTALL_DIR/arch_wayland_mouse_server.py"

# 4. Instalar servicio systemd de usuario (opcional)
SYSTEMD_USER_DIR="$HOME/.config/systemd/user"
mkdir -p "$SYSTEMD_USER_DIR"
cp "$(dirname "$0")/wayglide.service" "$SYSTEMD_USER_DIR/"

systemctl --user daemon-reload
systemctl --user enable --now wayglide.service

echo ""
echo "✅ ¡Configuración completada con éxito!"
echo "------------------------------------------------------------"
# Obtener IP local en la red Wi-Fi / Ethernet
LOCAL_IP=$(ip -4 route get 1.1.1.1 2>/dev/null | awk '{print $7}')
echo "📡 Tu IP de Arch Linux es: $LOCAL_IP"
echo "🔌 Puerto por defecto: 8888"
echo "🤖 En la app Android, ve a la pestaña 'HOST' e ingresa: $LOCAL_IP"
echo "------------------------------------------------------------"
echo "Para ver el estado del servidor en segundo plano:"
echo "  systemctl --user status wayglide.service"
echo "Para ver los logs en tiempo real:"
echo "  journalctl --user -u wayglide.service -f"
echo "------------------------------------------------------------"
