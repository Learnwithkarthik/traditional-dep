#!/usr/bin/env bash
set -euo pipefail

APP_USER="studentportal"
APP_DIR="/opt/student-portal"
JAR_SOURCE="${1:-target/student-portal.jar}"

if [[ ! -f "$JAR_SOURCE" ]]; then
  echo "JAR not found: $JAR_SOURCE"
  echo "Run: mvn clean package"
  exit 1
fi

sudo apt-get update
sudo apt-get install -y openjdk-17-jre-headless

if ! id "$APP_USER" >/dev/null 2>&1; then
  sudo useradd --system --home "$APP_DIR" --shell /usr/sbin/nologin "$APP_USER"
fi

sudo mkdir -p "$APP_DIR/data"
sudo cp "$JAR_SOURCE" "$APP_DIR/student-portal.jar"
sudo cp deploy/student-portal.service /etc/systemd/system/student-portal.service
sudo chown -R "$APP_USER:$APP_USER" "$APP_DIR"

sudo systemctl daemon-reload
sudo systemctl enable student-portal
sudo systemctl restart student-portal

echo
echo "Application deployed."
echo "Status: sudo systemctl status student-portal"
echo "Logs:   sudo journalctl -u student-portal -f"
