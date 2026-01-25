# 🚀 CI/CD Infrastructure для Selenium Тестирования

Полнофункциональная локальная инфраструктура для автоматизированного тестирования с интеграцией Git → Jenkins → Selenium Grid на базе Docker.

---

## 📋 Содержание

- [Возможности](#-возможности)
- [Архитектура](#️-архитектура)
- [Структура проекта](#-структура-проекта)
- [Сервисы Docker](#-сервисы-docker)
- [Быстрый старт](#-быстрый-старт)
- [Настройка инфраструктуры](#️-настройка-инфраструктуры)
- [Использование](#-использование)
- [Troubleshooting](#-troubleshooting)
- [Полезные команды](#-полезные-команды)

---

## 🎯 Возможности

✅ **Полный CI/CD цикл** - Git Push → Webhook → Jenkins Build → Selenium Tests  
✅ **Локальный Git сервер** (Gitea) с webhook интеграцией  
✅ **Jenkins Pipeline** с автоматическим триггером на push  
✅ **Selenium Grid** для параллельного запуска тестов  
✅ **Кастомный Chrome Node** с предзагруженным профилем пользователя  
✅ **Docker Compose** - запуск всей инфраструктуры одной командой  
✅ **Автоматизация настройки** Jenkins Agent через bash-скрипт  

---

## 🏗️ Архитектура

```
┌─────────────────┐
│  Developer      │
│  (Git Push)     │
└────────┬────────┘
         │
         v
┌─────────────────┐
│     Gitea       │ (localhost:3000)
│  Git Server     │
└────────┬────────┘
         │ Webhook
         v
┌─────────────────┐
│    Jenkins      │ (localhost:8080)
│  CI/CD Server   │
│                 │
│  Pipeline:      │
│  1. Checkout    │
│  2. Maven Build │
│  3. Run Tests   │
└────────┬────────┘
         │
         v
┌─────────────────────────────────┐
│      Selenium Grid              │
│  ┌──────────┐   ┌─────────────┐│
│  │   Hub    │◄──┤ Chrome Node ││ (Custom)
│  │ :4444    │   │ (Profile)   ││
│  └──────────┘   └─────────────┘│
└─────────────────────────────────┘
         │
         v
┌─────────────────┐
│  SauceDemo.com  │
│  Test Target    │
└─────────────────┘
```

### Поток работы:

1. **Push изменений** в Gitea репозиторий
2. **Webhook** отправляет запрос на Jenkins
3. **Jenkins Pipeline** начинает выполнение:
   - Checkout кода из Git
   - Maven сборка проекта (`mvn clean package`)
   - Запуск тестов через Selenium Hub (`mvn test`)
4. **Selenium Hub** распределяет тесты на Chrome Node
5. **Chrome Node** выполняет тесты с кастомным профилем
6. **Результаты** сохраняются в Jenkins

---

## 📁 Структура проекта

```
pdp/
├── docker-compose.yml          # 🐳 Оркестрация всех сервисов
├── Dockerfile                  # 🛠️ Кастомный Chrome Node с профилем
├── Jenkinsfile                 # 📋 Pipeline для CI/CD
├── pom.xml                     # ☕ Maven конфигурация
├── start_agent.sh              # 🤖 Автоматизация настройки Jenkins Agent
├── chrome-profile/             # 👤 Предзагруженный профиль Chrome
│   └── Default/                # (Товар в корзине SauceDemo)
├── src/
│   ├── main/java/
│   │   ├── config/             # Конфигурация тестов
│   │   ├── driver/             # WebDriver Factory и Manager
│   │   ├── locators/           # Page Object локаторы
│   │   └── pages/              # Page Object Model классы
│   └── test/
│       ├── java/
│       │   ├── base/           # Базовые классы для тестов
│       │   └── tests/          # 🧪 CartTest - проверка корзины
│       └── resources/
│           └── testng.xml      # TestNG suite конфигурация
└── target/                     # Maven output
```

---

## 🐳 Сервисы Docker

### 1. **Gitea** (Git Server)

- **Порт**: `3000`
- **Назначение**: Локальный Git сервер с веб-интерфейсом
- **Функции**:
  - Хранение репозиториев
  - Webhook интеграция с Jenkins
  - Web UI для управления кодом
- **URL**: http://localhost:3000

### 2. **Jenkins** (CI/CD Server)

- **Порт**: `8080` (Web UI), `50000` (Agent)
- **Назначение**: Автоматизация сборки и тестирования
- **Функции**:
  - Pipeline выполнение
  - Webhook триггеры
  - Интеграция с Maven и Selenium
- **URL**: http://localhost:8080

### 3. **Selenium Hub**

- **Порт**: `4444`
- **Назначение**: Центральный узел для распределения тестов
- **Функции**:
  - Маршрутизация тестов к нодам
  - Управление сессиями браузеров
  - WebDriver endpoint
- **URL**: http://localhost:4444

### 4. **Chrome Node** (Custom Image)

- **Image**: `arturpo/node-chrome:latest`
- **Docker Hub**: https://hub.docker.com/repository/docker/arturpo/node-chrome
- **Особенность**: Кастомный профиль Chrome с предзагруженными данными
- **Профиль содержит**:
  - Сохраненные cookies для https://www.saucedemo.com/
  - Добавленный товар в корзину ("Sauce Labs Backpack")
  - Доказательство кастомизации образа

**Dockerfile кастомизация:**

```dockerfile
FROM selenium/node-chrome:latest
# Копируем профиль с сохраненными данными
COPY --chown=seluser:seluser chrome-profile/ /home/seluser/chrome-profile/
# Настраиваем Chrome для использования профиля
ENV SE_NODE_STEREOTYPE='{ \
    "browserName": "chrome", \
    "goog:chromeOptions": { \
      "args": [ \
        "--user-data-dir=/home/seluser/chrome-profile", \
        "--profile-directory=Default", \
        "--no-sandbox" \
      ] \
    } \
  }'
```

---

## 🚀 Быстрый старт

### Предварительные требования

- **Операционная система**: Ubuntu 20.04+ (или WSL2 на Windows)
- **Docker**: v20.10+
- **Docker Compose**: v2.0+
- **Java**: OpenJDK 21
- **Maven**: 3.8+
- **Git**: 2.30+

### Проверка установки зависимостей

```bash
# Docker
docker --version
docker-compose --version

# Java
java -version

# Maven
mvn -version

# Git
git --version
```

### Установка зависимостей (Ubuntu)

Если что-то не установлено:

```bash
# Обновление пакетов
sudo apt update

# Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
sudo usermod -aG docker $USER
newgrp docker

# Docker Compose
sudo apt install docker-compose-plugin

# Java
sudo apt install openjdk-21-jdk

# Maven
sudo apt install maven

# Git
sudo apt install git
```

---

## 🛠️ Настройка инфраструктуры

### Шаг 1: Клонирование проекта

```bash
# Клонируйте репозиторий (или скачайте архив)
git clone <your-repo-url>
cd pdp
```

### Шаг 2: Запуск Docker Compose

```bash
# Запустить все сервисы
docker-compose up -d

# Проверить статус
docker-compose ps
```

Вы должны увидеть 4 запущенных контейнера:
- `gitea`
- `jenkins-master`
- `selenium-hub`
- `node-chrome`

```bash
# Просмотр логов (опционально)
docker-compose logs -f
```

---

### Шаг 3: Настройка Gitea (первый запуск)

1. **Откройте браузер**: http://localhost:3000

2. **Первичная настройка** (при первом запуске):
   - Нажмите "Register" или дождитесь страницы установки
   - Оставьте настройки по умолчанию (SQLite, localhost)
   - Создайте администратора:
     - **Username**: `admin` (рекомендуется)
     - **Password**: `admin123` (или свой)
     - **Email**: `admin@local.dev`
   - Нажмите "Install Gitea"

3. **Создайте новый репозиторий**:
   - Нажмите кнопку "+" → "New Repository"
   - **Repository Name**: `selenium-grid-demo`
   - **Visibility**: Public или Private (на ваш выбор)
   - Нажмите "Create Repository"

4. **Добавьте Webhook**:
   - Зайдите в репозиторий → **Settings** → **Webhooks** → **Add Webhook** → **Gitea**
   - **Target URL**: `http://jenkins:8080/generic-webhook-trigger/invoke?token=gitea-webhook`
   - **HTTP Method**: `POST`
   - **POST Content Type**: `application/json`
   - **Trigger On**: `Push events`
   - **Active**: ✅
   - Нажмите "Add Webhook"

5. **Запушьте код в Gitea**:

```bash
# В директории проекта
git remote add gitea http://localhost:3000/admin/selenium-grid-demo.git
git add .
git commit -m "Initial commit"
git push gitea main  # или master
```

> **Важно**: Если у вас уже есть origin remote, используйте другое имя (например, `gitea`).

---

### Шаг 4: Настройка Jenkins (первый запуск)

1. **Откройте браузер**: http://localhost:8080

2. **Unlock Jenkins**:
   ```bash
   # Получите начальный пароль
   docker exec jenkins-master cat /var/jenkins_home/secrets/initialAdminPassword
   ```
   - Скопируйте пароль и вставьте в поле

3. **Установка плагинов**:
   - Выберите **"Install suggested plugins"**
   - Дождитесь завершения установки
   - **Дополнительно установите**:
     - `Generic Webhook Trigger Plugin`
     - `Pipeline: Stage View Plugin`
   
   **Как установить дополнительные плагины:**
   - Перейдите: **Manage Jenkins** → **Manage Plugins**
   - Вкладка **Available**
   - Найдите плагины через поиск
   - Установите и перезапустите Jenkins

4. **Создайте администратора**:
   - **Username**: `admin` (рекомендуется)
   - **Password**: `admin123` (или свой)
   - **Full Name**: `Admin`
   - **Email**: `admin@local.dev`

5. **Jenkins URL**:
   - Оставьте: `http://localhost:8080/`
   - Нажмите "Save and Finish"

---

### Шаг 5: Настройка Jenkins Agent

#### 5.1. Создание Node в Jenkins

1. **Перейдите**: http://localhost:8080
2. **Manage Jenkins** → **Manage Nodes and Clouds** → **New Node**
3. **Настройки**:
   - **Node name**: `master`
   - **Type**: Permanent Agent
   - Нажмите "Create"

4. **Конфигурация Node**:
   - **Name**: `master`
   - **Description**: `Ubuntu agent for Selenium tests`
   - **Number of executors**: `2`
   - **Remote root directory**: `/home/<your-username>/jenkins`
     - ⚠️ **Замените** `<your-username>` на ваше имя пользователя Ubuntu
     - Например: `/home/apohil/jenkins`
   - **Labels**: `ubuntu`
   - **Usage**: `Use this node as much as possible`
   - **Launch method**: `Launch agent by connecting it to the controller`
   - Нажмите **Save**

5. **Получите Secret Key**:
   - После сохранения вы увидите команду подключения
   - Скопируйте **Secret** (длинная строка, например: `a1b2c3d4e5f6...`)
   - Сохраните его - понадобится для скрипта

> **Пример Secret**: `3f8a91b2c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1`

---

#### 5.2. Запуск Agent через скрипт

Скрипт `start_agent.sh` автоматизирует:
- ✅ Добавление `gitea` и `jenkins` в `/etc/hosts`
- ✅ Проверку Java
- ✅ Создание директории `~/jenkins`
- ✅ Скачивание `agent.jar`
- ✅ Создание systemd службы
- ✅ Автоматический запуск агента

**Запустите скрипт:**

```bash
# Сделайте скрипт исполняемым
chmod +x start_agent.sh

# Запустите с вашим Secret Key
sudo ./start_agent.sh <YOUR_SECRET_KEY>

# Пример:
sudo ./start_agent.sh 3f8a91b2c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1
```

**Что произойдет:**

```
Проверка сетевых настроек...
Добавлена запись gitea в /etc/hosts
Добавлена запись jenkins в /etc/hosts
--- 🚀 Настройка агента для пользователя: apohil ---
✅ Директория готова: /home/apohil/jenkins
📥 Скачиваю agent.jar с http://jenkins:8080/...
✅ Файл agent.jar успешно загружен.
⚙️ Создание системной службы...
🔄 Перезапуск служб...
--- ✨ ВСЁ ГОТОВО! ✨ ---
Статус службы:
   Active: active (running)
```

**Проверьте статус:**

```bash
# Статус службы
sudo systemctl status jenkins-agent

# Логи службы (для отладки)
sudo journalctl -u jenkins-agent -f
```

**В Jenkins UI:**
- Перейдите: **Manage Jenkins** → **Manage Nodes and Clouds**
- Node `master` должен быть **🟢 Online**

---

### Шаг 6: Создание Pipeline в Jenkins

1. **Создайте новый Pipeline**:
   - Jenkins Dashboard → **New Item**
   - **Item name**: `selenium-grid-demo` (или любое другое)
   - **Type**: Pipeline
   - Нажмите **OK**

2. **Конфигурация Pipeline**:
   
   **General:**
   - ✅ `GitHub project` (необязательно)
   
   **Build Triggers:**
   - *(Webhook уже настроен в Jenkinsfile через GenericTrigger)*

   **Pipeline:**
   - **Definition**: `Pipeline script from SCM`
   - **SCM**: `Git`
   - **Repository URL**: `http://gitea:3000/admin/selenium-grid-demo.git`
     - ⚠️ Используйте `gitea` вместо `localhost` (Docker network)
   - **Credentials**: `None` (если репозиторий публичный)
     - Для приватного: **Add** → Jenkins → Username/Password
   - **Branch Specifier**: `*/main` (или `*/master`)
   - **Script Path**: `Jenkinsfile`
   
   - Нажмите **Save**

3. **Первый запуск вручную**:
   - Нажмите **Build Now**
   - Дождитесь завершения
   - Проверьте **Console Output** - все стадии должны быть зелеными ✅

---

### Шаг 7: Проверка Webhook интеграции

Теперь, когда все настроено, проверим автоматический запуск:

```bash
# Внесите изменение в код
echo "# Test change" >> README.md

# Commit и Push
git add .
git commit -m "Test webhook trigger"
git push gitea main
```

**Что должно произойти:**
1. Gitea отправит webhook на Jenkins
2. Jenkins автоматически запустит Pipeline
3. Вы увидите новый build в Jenkins UI

**Проверьте:**
- Jenkins Dashboard → `selenium-grid-demo` → Build History
- Должен появиться новый build

---

## 📖 Использование

### Pipeline этапы (Jenkinsfile)

Pipeline состоит из 3 стадий:

```groovy
pipeline {
    agent { label 'ubuntu' }  // Использует ваш агент с label 'ubuntu'
    
    stages {
        stage('Checkout') {
            // Клонирование кода из Gitea
        }
        
        stage('Build') {
            // Maven сборка: mvn clean package -DskipTests
        }
        
        stage('Run UI Tests') {
            // Запуск тестов: mvn test через Selenium Hub
        }
    }
}
```

**Generic Webhook Trigger:**

```groovy
triggers {
    GenericTrigger(
        token: 'gitea-webhook',  // Токен из webhook URL
        causeString: 'Triggered by Gitea Push'
    )
}
```

> **Изменение токена**: Если хотите использовать свой токен, измените:
> 1. `token:` в `Jenkinsfile`
> 2. URL в webhook Gitea

---

### Тестовый сценарий (CartTest)

Проект содержит один тест, который проверяет **кастомный профиль Chrome**:

**Файл**: `src/test/java/tests/CartTest.java`

**Что тестируется:**
1. Открывается https://www.saucedemo.com/
2. Логин: `standard_user` / `secret_sauce`
3. Переход в корзину
4. **Проверка товара**: `Sauce Labs Backpack` (добавлен в профиле!)
5. **Проверка цены**: `$29.99`

**Ожидаемый результат:**
- ✅ Товар уже находится в корзине (благодаря кастомному профилю)
- ✅ Это доказывает, что используется ваш Docker образ с профилем

---

### Локальный запуск тестов

Вы можете запускать тесты локально (без Jenkins):

```bash
# Убедитесь, что Selenium Grid запущен
docker-compose up -d selenium-hub node-chrome

# Запуск через Maven
mvn test -DsuiteXmlFile=src/test/resources/testng.xml -Dselenium.hub.url=http://localhost:4444/wd/hub

# Или только сборка
mvn clean package -DskipTests
```

---

## 🐛 Troubleshooting

### Проблема: Jenkins Node не подключается

**Симптомы:**
- Node статус: 🔴 Offline

**Решение:**

```bash
# 1. Проверьте логи агента
sudo journalctl -u jenkins-agent -n 50

# 2. Убедитесь что Jenkins доступен
curl http://localhost:8080

# 3. Проверьте /etc/hosts
cat /etc/hosts | grep jenkins

# 4. Перезапустите агент
sudo systemctl restart jenkins-agent

# 5. Проверьте Secret Key (в Jenkins UI)
# Manage Jenkins → Manage Nodes → master → Secret
```

---

### Проблема: Webhook не срабатывает

**Симптомы:**
- Push в Gitea не триггерит Jenkins

**Решение:**

```bash
# 1. Проверьте webhook в Gitea
# Settings → Webhooks → Recent Deliveries

# 2. Проверьте Generic Webhook Trigger Plugin
# Manage Jenkins → Manage Plugins → Installed

# 3. Проверьте токен
# Jenkinsfile: token: 'gitea-webhook'
# Webhook URL: ...?token=gitea-webhook

# 4. Тестовый webhook вручную (из контейнера)
docker exec gitea curl -X POST \
  http://jenkins:8080/generic-webhook-trigger/invoke?token=gitea-webhook
```

---

### Проблема: Тесты не запускаются на Selenium Grid

**Симптомы:**
- Pipeline падает на стадии `Run UI Tests`

**Решение:**

```bash
# 1. Проверьте статус Grid
curl http://localhost:4444/status | jq

# Ожидаемый ответ:
# "ready": true
# "nodes": [{ "status": "UP" }]

# 2. Проверьте логи Hub и Node
docker-compose logs selenium-hub
docker-compose logs node-chrome

# 3. Убедитесь что node-chrome зарегистрирован
# Откройте в браузере:
# http://localhost:4444/ui

# 4. Проверьте HUB_URL в Jenkinsfile
# environment { HUB_URL = "http://localhost:4444/wd/hub" }
```

---

### Проблема: Docker Compose не запускается

**Симптомы:**
- `docker-compose up -d` падает с ошибкой

**Решение:**

```bash
# 1. Проверьте Docker
docker ps
docker info

# 2. Освободите порты (если заняты)
sudo lsof -i :3000  # Gitea
sudo lsof -i :8080  # Jenkins
sudo lsof -i :4444  # Selenium Hub

# 3. Пересоздайте контейнеры
docker-compose down
docker-compose up -d --force-recreate

# 4. Проверьте логи
docker-compose logs -f
```

---

### Проблема: Maven не находит Selenium Hub

**Симптомы:**
- `Could not connect to Selenium Hub`

**Решение:**

```bash
# 1. Jenkins Agent должен иметь доступ к localhost:4444
# Проверьте на хосте (не в контейнере):
curl http://localhost:4444/status

# 2. В Jenkinsfile используется localhost (не selenium-hub)
# environment { HUB_URL = "http://localhost:4444/wd/hub" }

# 3. Убедитесь что порты проброшены в docker-compose.yml
# ports:
#   - "4444:4444"
```

---

## 🔧 Полезные команды

### Docker

```bash
# Статус контейнеров
docker-compose ps

# Перезапуск всех сервисов
docker-compose restart

# Перезапуск конкретного сервиса
docker-compose restart jenkins

# Остановка всех сервисов
docker-compose down

# Остановка + удаление volumes (ОСТОРОЖНО!)
docker-compose down -v

# Логи всех сервисов
docker-compose logs -f

# Логи конкретного сервиса
docker-compose logs -f jenkins
docker-compose logs -f selenium-hub

# Зайти внутрь контейнера
docker exec -it jenkins-master bash
docker exec -it gitea bash
```

---

### Jenkins Agent

```bash
# Статус службы
sudo systemctl status jenkins-agent

# Запуск
sudo systemctl start jenkins-agent

# Остановка
sudo systemctl stop jenkins-agent

# Перезапуск
sudo systemctl restart jenkins-agent

# Логи в реальном времени
sudo journalctl -u jenkins-agent -f

# Последние 100 строк логов
sudo journalctl -u jenkins-agent -n 100

# Удалить службу (если нужно переустановить)
sudo systemctl stop jenkins-agent
sudo systemctl disable jenkins-agent
sudo rm /etc/systemd/system/jenkins-agent.service
sudo systemctl daemon-reload
```

---

### Maven

```bash
# Сборка без тестов
mvn clean package -DskipTests

# Запуск тестов (локально)
mvn test -DsuiteXmlFile=src/test/resources/testng.xml

# Запуск с Selenium Hub
mvn test -DsuiteXmlFile=src/test/resources/testng.xml -Dselenium.hub.url=http://localhost:4444/wd/hub

# Очистка
mvn clean

# Показать дерево зависимостей
mvn dependency:tree

# Обновить зависимости
mvn clean install -U
```

---

### Git (Gitea)

```bash
# Добавить Gitea remote
git remote add gitea http://localhost:3000/admin/selenium-grid-demo.git

# Проверить remotes
git remote -v

# Push в Gitea
git push gitea main

# Pull из Gitea
git pull gitea main

# Клонировать из Gitea
git clone http://localhost:3000/admin/selenium-grid-demo.git
```

---

### Selenium Grid

```bash
# Статус Grid (JSON)
curl http://localhost:4444/status | jq

# Веб-интерфейс Grid
# Открыть в браузере: http://localhost:4444/ui

# Список доступных сессий
curl http://localhost:4444/status | jq '.value.nodes[].slots'

# Перезапуск Node
docker-compose restart node-chrome
```

---

## 📊 Мониторинг

### Jenkins

- **URL**: http://localhost:8080
- **Dashboards**:
  - Build History
  - Console Output
  - Pipeline Stage View
  - Workspace

### Gitea

- **URL**: http://localhost:3000
- **Разделы**:
  - Repositories
  - Webhook Deliveries
  - Activity

### Selenium Grid

- **URL**: http://localhost:4444/ui
- **Информация**:
  - Количество нод
  - Активные сессии
  - Доступные браузеры

---

## 📝 Дополнительная информация

### Структура Page Object Model

Проект использует **Page Object Model (POM)** паттерн:

```
pages/
├── BasePage.java           # Базовый класс для всех страниц
├── LoginPage.java          # Страница логина
├── InventoryPage.java      # Страница каталога
├── CartPage.java           # Страница корзины
└── Pages.java              # Фабрика для создания страниц

locators/
├── LoginPageLocators.java  # Локаторы страницы логина
├── InventoryPageLocators.java
└── CartPageLocators.java
```

### WebDriver Factory

Проект поддерживает два режима запуска:

1. **Local** - локальный ChromeDriver
2. **Remote** - Selenium Grid (используется в Jenkins)

**Конфигурация**: `src/test/resources/testng.xml`

```xml
<parameter name="run.mode" value="remote"/>
<parameter name="browser" value="chrome"/>
```

---

## 🚀 Возможные улучшения

- [ ] Добавить параллельный запуск тестов
- [ ] Интеграция с Allure Report
- [ ] Email уведомления из Jenkins
- [ ] Slack интеграция для билд статусов
- [ ] Docker Registry для приватных образов
- [ ] Kubernetes deployment
- [ ] Добавить Firefox/Edge nodes
- [ ] Мониторинг через Grafana + Prometheus

---

## 📚 Полезные ссылки

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose](https://docs.docker.com/compose/)
- [Gitea Documentation](https://docs.gitea.io/)
- [Jenkins Pipeline](https://www.jenkins.io/doc/book/pipeline/)
- [Selenium Grid](https://www.selenium.dev/documentation/grid/)
- [TestNG Documentation](https://testng.org/doc/)
- [Maven Surefire Plugin](https://maven.apache.org/surefire/maven-surefire-plugin/)
- [Generic Webhook Trigger Plugin](https://plugins.jenkins.io/generic-webhook-trigger/)

---

## 📄 Требования к системе

| Компонент       | Минимум      | Рекомендуется |
|----------------|--------------|---------------|
| CPU            | 2 cores      | 4+ cores      |
| RAM            | 4 GB         | 8+ GB         |
| Disk Space     | 10 GB        | 20+ GB        |
| OS             | Ubuntu 20.04 | Ubuntu 22.04  |
| Docker         | 20.10+       | 24.0+         |
| Docker Compose | 2.0+         | 2.20+         |
| Java           | OpenJDK 21   | OpenJDK 21    |
| Maven          | 3.8+         | 3.9+          |
| Git            | 2.30+        | 2.40+         |

---

## 🤝 Поддержка

При возникновении проблем:

1. **Проверьте логи**:
   ```bash
   docker-compose logs -f
   sudo journalctl -u jenkins-agent -f
   ```

2. **Проверьте статус сервисов**:
   ```bash
   docker-compose ps
   sudo systemctl status jenkins-agent
   ```

3. **Проверьте доступность портов**:
   ```bash
   curl http://localhost:3000  # Gitea
   curl http://localhost:8080  # Jenkins
   curl http://localhost:4444/status  # Selenium Hub
   ```

4. **Пересоздайте инфраструктуру**:
   ```bash
   docker-compose down
   docker-compose up -d
   sudo systemctl restart jenkins-agent
   ```

---

## 📄 Лицензия

MIT License

---

## 👨‍💻 Автор

Проект создан в рамках задачи для углубления знаний в управлении инфраструктурой автоматизированного тестирования.

**Технологии**: Ubuntu, Docker, Jenkins, Selenium Grid, Maven, TestNG, Java

---

**🎉 Удачи в настройке и тестировании!**
