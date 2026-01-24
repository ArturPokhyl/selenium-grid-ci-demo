FROM selenium/node-chrome:latest

USER root
# Создаем папку в контейнере
RUN mkdir -p /home/seluser/chrome-profile

# Копируем профиль из проекта в образ
COPY --chown=seluser:seluser chrome-profile/ /home/seluser/chrome-profile/

# На всякий случай еще раз чистим локи внутри образа
RUN rm -f /home/seluser/chrome-profile/SingletonLock && \
    rm -f /home/seluser/chrome-profile/Default/SingletonLock

RUN chown -R seluser:seluser /home/seluser/chrome-profile && \
    chmod -R 777 /home/seluser/chrome-profile

USER seluser

# В аргументах Chrome указываем путь к этой папке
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