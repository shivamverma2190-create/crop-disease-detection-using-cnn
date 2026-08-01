#!/bin/bash
# ====================================================================
# Automatic AWS EC2 Deployment Script for Crop Disease Detection App
# Optimized for AWS Free Tier (t2.micro / t3.micro / t2.small) & Large
# ====================================================================

set -e

echo "🌱 Starting Crop Disease Detection AWS EC2 Installation..."

# 0. Setup 2GB Swap File for Free Tier Memory Safety (t2.micro / t3.micro)
if [ ! -f /swapfile ]; then
    echo "💾 Creating 2GB Swap memory space for Free Tier compatibility..."
    sudo fallocate -l 2G /swapfile 2>/dev/null || sudo dd if=/dev/zero of=/swapfile bs=1M count=2048
    sudo chmod 600 /swapfile
    sudo mkswap /swapfile
    sudo swapon /swapfile || true
    echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab || true
fi

# 1. Update package list and install OpenJDK 11 JRE + Unzip
echo "📦 Installing Java 11 JRE & system dependencies..."
sudo apt-get update -y
sudo apt-get install -y openjdk-11-jre-headless unzip ufw

# 2. Setup Application Directory
APP_DIR="/home/ubuntu/crop-disease-app"
echo "📁 Setting up directory at $APP_DIR..."
mkdir -p "$APP_DIR"

SCRIPT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
if [ "$SCRIPT_DIR" != "$APP_DIR" ]; then
    echo "📋 Copying application JAR and model file to $APP_DIR..."
    cp -f "$SCRIPT_DIR/CropDiseaseDetection-1.0-SNAPSHOT.jar" "$APP_DIR/" 2>/dev/null || true
    cp -f "$SCRIPT_DIR/crop_disease_model.zip" "$APP_DIR/" 2>/dev/null || true
fi

# 3. Create Systemd Service for Auto-Start on Boot (Memory Tuned for Micro/Free Tier)
echo "⚙️ Creating Systemd service '/etc/systemd/system/crop-app.service'..."
sudo bash -c "cat << 'EOF' > /etc/systemd/system/crop-app.service
[Unit]
Description=Crop Disease Detection Spring Boot & DL4J Engine
After=network.target

[Service]
User=ubuntu
WorkingDirectory=$APP_DIR
ExecStart=/usr/bin/java -Xmx512m -Dorg.bytedeco.javacpp.maxphysicalbytes=256M -jar $APP_DIR/CropDiseaseDetection-1.0-SNAPSHOT.jar
SuccessExitStatus=143
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF"

# 4. Open Port 8081 in Firewall
echo "🔒 Configuring UFW Firewall for Port 8081..."
sudo ufw allow 8081/tcp || true

# 5. Enable & Reload Systemd
echo "🚀 Enabling and starting crop-app service..."
sudo systemctl daemon-reload
sudo systemctl enable crop-app
sudo systemctl restart crop-app

echo "=========================================================="
echo "✅ DEPLOYMENT COMPLETE!"
echo "Status check: sudo systemctl status crop-app"
echo "View logs:     sudo journalctl -u crop-app -f"
echo "Web URL:       http://$(curl -s http://checkip.amazonaws.com):8081"
echo "=========================================================="
