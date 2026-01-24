#!/bin/bash

# --- БЛОК АВТОМАТИЗАЦИИ ИМЕН ХОСТОВ ---
# Проверяем, знает ли система, что gitea и jenkins — это локальная машина
echo "Проверка сетевых настроек..."
for host in "gitea" "jenkins"; do
    if ! grep -q "$host" /etc/hosts; then
        echo "127.0.0.1 $host" | sudo tee -a /etc/hosts > /dev/null
        echo "Добавлена запись $host в /etc/hosts"
    fi
done

# --- ОСНОВНЫЕ ПРОВЕРКИ ---

# 1. Запуск от root
if [ "$EUID" -ne 0 ]; then
  echo "❌ Ошибка: Пожалуйста, запустите скрипт через sudo!"
  exit 1
fi

# 2. Проверка ключа
if [ -z "$1" ]; then
    echo "❌ Ошибка: Не указан секретный ключ Jenkins!"
    echo "Использование: sudo ./setup_agent.sh <ВАШ_КЛЮЧ>"
    exit 1
fi

# 3. Проверка Java
if ! command -v java &> /dev/null; then
    echo "❌ Ошибка: Java не установлена! Установите её: sudo apt update && sudo apt install openjdk-21-jdk"
    exit 1
fi

# --- ПЕРЕМЕННЫЕ ---
REAL_USER=${SUDO_USER:-$(whoami)}
USER_HOME=$(getent passwd "$REAL_USER" | cut -d: -f6)
SECRET_KEY=$1
JENKINS_DIR="$USER_HOME/jenkins"
SERVICE_FILE="/etc/systemd/system/jenkins-agent.service"
# Используем имя 'jenkins', так как мы добавили его в hosts выше
JENKINS_URL="http://jenkins:8080/"

echo "--- 🚀 Настройка агента для пользователя: $REAL_USER ---"

# 1. Подготовка папки
mkdir -p "$JENKINS_DIR"
chown "$REAL_USER":"$REAL_USER" "$JENKINS_DIR"
echo "✅ Директория готова: $JENKINS_DIR"

# 2. Скачивание agent.jar
echo "📥 Скачиваю agent.jar с $JENKINS_URL..."
# Пытаемся скачать. Если не выйдет, попробуем через localhost
curl -sO "${JENKINS_URL}jnlpJars/agent.jar" || curl -sO "http://localhost:8080/jnlpJars/agent.jar"

if [ -f "agent.jar" ]; then
    mv agent.jar "$JENKINS_DIR/"
    chown "$REAL_USER":"$REAL_USER" "$JENKINS_DIR/agent.jar"
    echo "✅ Файл agent.jar успешно загружен."
else
    echo "❌ Ошибка: Не удалось скачать agent.jar. Убедитесь, что Jenkins запущен."
    exit 1
fi

# 3. Создание Systemd службы
echo "⚙️ Создание системной службы..."
cat > "$SERVICE_FILE" <<EOF
[Unit]
Description=Jenkins WSL Agent (Managed by script)
After=network.target

[Service]
Type=simple
User=$REAL_USER
WorkingDirectory=$JENKINS_DIR
# Используем localhost внутри службы для надежности проброса портов
ExecStart=/usr/bin/java -jar $JENKINS_DIR/agent.jar -url http://localhost:8080/ -secret $SECRET_KEY -name master -workDir "$JENKINS_DIR"
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

# 4. Запуск
echo "🔄 Перезапуск служб..."
systemctl daemon-reload
systemctl enable jenkins-agent
systemctl restart jenkins-agent

echo "--- ✨ ВСЁ ГОТОВО! ✨ ---"
echo "Статус службы:"
systemctl status jenkins-agent --no-pager | grep "Active:"