# Контекст проекта: «Онлайн Мирный» (Такси и Попутчики)

## 1. Текущий статус (MVP запущен в сети!)
- **Фокус:** На первом этапе раздел услуг и мастеров временно скрыт (перенесён на `/services`), корень сайта `/` перенаправляет сразу на биржу поездок `/rides`.
- **Сервер (VPS FirstVDS):** Ubuntu 24.04.5 LTS, 1 CPU, 2 ГБ RAM + 2 ГБ Swap, 40 ГБ SSD, IP: `168.113.189.100`.
- **Домен:** Зарегистрирован `online-mirniy-go.ru` (NS-серверы: `ns1.firstvds.ru`, `ns2.firstvds.ru`).
- **База данных на VPS:** PostgreSQL (`mirny_rides`, пользователь `mirny_user`).
- **Запуск на сервере:** Приложение собрано с профилем `prod` (`application-prod.properties`), загружено в `/opt/mirny/app.jar` и работает как служба `systemd` (`mirny.service`) на порту `8080` за прокси-сервером **Nginx** (Apache2 удалён).

---

## 2. Стек и архитектура
- **Backend:** Java 17, Spring Boot 4.2.0, Spring Data JPA, Spring Security, Thymeleaf, Lombok.
- **БД:** H2 (локально для разработки) + PostgreSQL (`prod` на VPS).
- **Frontend:** Мобильный веб-интерфейс (HTML/CSS/Vanilla JS), привязка пользователей без регистрации через `localStorage` (`mirny_device_id`).
- **Локальный путь проекта на ПК:** `D:\OnlineMirniy\OnlineMirniy`

---

## 3. Реализованный функционал раздела поездок (`/rides` и `/request/{id}`)
1. **Форма создания заявки (`rides.html`):**
    - Переключатель ролей: `🙋‍♂️ Я пассажир` (`CLIENT`) / `🚘 Я водитель` (`MASTER`).
    - Выбор направления: `🏙 По городу` (`CITY`, автоудаление через 15 мин), `🚆 В Плесецк` (`PLESETSK`), `🚗 Межгород` (`INTERCITY`).
    - Раздельный ввод **«Откуда»** и **«Куда»** с кнопкой смены мест `⇅` и встроенным **автодополнением улиц и объектов г. Мирного** (`mirnyPlaces`).
    - Быстрые ценовые чипы, автосохранение телефона, теги комментариев (`С багажом`, `С ребёнком`, `Доставка`, `Срочно`).
2. **Звуковой радар для водителей:**
    - Тумблер «📡 Радар новых заказов» на `/rides` опрашивает `GET /api/v1/rides/open` каждые 4 секунды, обновляет ленту без перезагрузки и подаёт звуковой сигнал (`AudioContext`) при новой заявке.
3. **Лента недавних выполненных поездок:**
    - Блок «🕒 Недавно выполненные поездки в Мирном» (серые карточки из реальных `TAKEN`/`CLOSED` заказов за 24 часа + 3 стартовых примера, пока реальных меньше 3).
4. **Чат заказа (`request-chat.html`):**
    - Закреплённая снизу панель ввода с быстрыми фразами, мгновенная отправка сообщений (Optimistic UI), автообновление каждые 2.5 сек, крупное выделение госномера авто, скрытие телефона заказчика от него самого.

---

## 4. Текущий шаг (на чём остановились)
1. **Привязка A-записи домена `online-mirniy-go.ru` на IP `168.113.189.100`** (запрос в поддержку FirstVDS или через бесплатный DNS-хостинг).
2. **Настройка Nginx и выпуск SSL-сертификата (`https://online-mirniy-go.ru`)** через `certbot --nginx`.

---

## 5. План дальнейшего развития
1. **PWA-манифест (`manifest.json`):** установка сайта иконкой на главный экран iOS и Android сразу после включения HTTPS.
2. **Базовая безопасность на VPS:** включение фаервола `ufw` и ежедневного `pg_dump` бэкапа базы.
3. **Нативное Android-приложение (Java + Retrofit + MVVM):** доработка JSON REST API для действий с заказом и фоновый сервис радара.
4. **Возврат раздела услуг и мастеров:** загрузка фото работ на VPS и открытие каталога `/services`.

• Сервер и домен: данные VPS (168.113.189.100), настройки Nginx, путь деплоя /opt/mirny/app.jar и точные команды сборки через Gradle (./gradlew clean bootJar -x test).
• Интеграции: ID приложения ВКонтакте (55004363), нюанс подключения VK ID SDK и структура PWA-иконки «Городской хаб».
• Архитектура кода: описание всех сущностей БД (AppUser, ServiceRequest, RequestMessage), контроллеров (ProfileController, HomeController, RequestChatController), конфигурации безопасности и шаблонов.
• Текущий этап и план: чек-лист деплоя и проверки авторизации VK ID на https://online-mirniy-go.ru, а также следующие шаги (настройка ufw, автобэкап PostgreSQL и страница /privacy).
Скачайте файл online_mirniy_context.md, прикрепите его первым сообщением в новом чате и напишите, что готовы залить сборку на сервер — мы сразу продолжим с этого места!




НОВАя верси настроенно авторизация через вк поменяли дизайн 
# Контекст проекта «Онлайн Мирный» (OnlineMirniy)

## 1. Общее описание и статус
- **Домен:** `https://online-mirniy-go.ru` (SSL настроен через Nginx + Let's Encrypt).
- **VPS:** Ubuntu 24.04.5 LTS, IP `168.113.189.100`, приложение запущено как systemd-служба `mirny.service` на порту `8080`.
- **БД:** PostgreSQL 16 (`mirny_rides`, схема `public`).
- **Безопасность и бэкапы:** Фаервол `ufw` активен (открыты только SSH 22 и Nginx 80/443). Ежедневный автобэкап БД настроен через `cron` (`/opt/mirny/backup_db.sh` в 03:00 в `/opt/mirny/backups/`, хранение 14 дней).
- **Текущий этап:** Веб-часть и PWA полностью готовы и оформлены в фирменной палитре («Ночной Мирный» `#0F172A` + золото `#F59E0B` + изумруд `#10B981`). Переходим к созданию **нативного Android-приложения (Java + Retrofit + MVVM + Foreground Service)**.

---

## 2. Авторизация и интеграции
- **VK ID (Web-платформа):** `CLIENT_ID = 55011618`, `REDIRECT_URI = https://online-mirniy-go.ru`. Реализована по протоколу OAuth 2.1 (PKCE) напрямую через `id.vk.ru` без внешних CDN.
- **VK Mini Apps:** `APP_ID = 55004363`.
- **Политика конфиденциальности:** доступна по адресу `/privacy` (`privacy.html`).

---

## 3. Структура серверного проекта (Spring Boot 4.2.0 / Java 17)
Путь на ПК: `/d/OnlineMirniy/OnlineMirniy`

### Контроллеры (`src/main/java/com/example/OnlineMirniy/controller/`):
- `HomeController.java` — маршруты `/` (с перехватом `?code=&device_id=` от VK ID и редиректом на `/profile`), `/privacy`, `/services`, `/rides`, `POST /rides/create`, `POST /requests/create`, `GET /api/v1/rides/open`.
- `ProfileController.java` — маршруты `GET /profile`, `POST /api/v1/auth/vk`, `POST /profile/save`, `POST /profile/logout`.
- `RequestController.java` — страница чата поездки `/request/{id}`, принятие (`/take`), отказ (`/release`), завершение (`/close`), статус (`/api/v1/requests/{id}/status`) и сообщения (`/api/v1/requests/{id}/messages`).

### Конфигурация и сущности:
- `config/SecurityConfig.java` — CSRF отключён для `/api/**`, `/rides/create`, `/requests/create`, `/request/**`; сессии `SessionCreationPolicy.ALWAYS`; `/admin/**` закрыт авторизацией.
- `entity/AppUser.java` — поля `id`, `vkId`, `fullName`, `avatarUrl`, `phone`, `carInfo`, `blocked`, `createdAt`.
- `entity/ServiceRequest.java` — заявки (`requestType = "RIDE"` или `"SERVICE"`, `role = "CLIENT"` или `"MASTER"`, `routeDirection = "CITY" | "PLESETSK" | "INTERCITY"`, `status = "OPEN" | "TAKEN" | "CLOSED"`, `takenByInfo`, `contactPhone`, `deviceId`, `expiresAt`).

### Шаблоны и статика (`src/main/resources/`):
- `templates/rides.html` — главная страница такси и попутчиков с радаром заказов (опрос каждые 4 сек + Web Audio API сигнал) и регистрацией PWA Service Worker.
- `templates/request-chat.html` — чат поездки с автообновлением статуса каждые 2,5 сек и выделением госномера авто.
- `templates/profile.html` — личный кабинет с входом через VK ID, сохранением телефона и данных автомобиля.
- `templates/privacy.html` — политика обработки персональных данных (152-ФЗ).
- `static/manifest.json`, `static/sw.js`, `static/icon.svg`, `static/icon-192.png`, `static/icon-512.png`.

---

## 4. Команды деплоя (из Git Bash на ПК)
1. Сборка в IntelliJ IDEA: `Gradle -> Tasks -> build -> bootJar`.
2. Загрузка и перезапуск на VPS:
```bash
cd /d/OnlineMirniy/OnlineMirniy/build/libs
rm -f *-plain.jar
scp *.jar root@168.113.189.100:/opt/mirny/app.jar
ssh root@168.113.189.100 "systemctl restart mirny.service && journalctl -u mirny.service -f"
```

---

## 5. Следующая задача (Новый чат)
1. Добавить на бэкенд `MobileApiController.java` с JSON REST API методами для Android-приложения (`POST /api/v1/rides`, `POST /api/v1/requests/{id}/take`, `POST /api/v1/requests/{id}/release`, `POST /api/v1/requests/{id}/close`).
2. Разработать нативное Android-приложение на **Java (Retrofit + MVVM)** с тремя экранами и `ForegroundService` для фонового радара новых заказов со звуковым оповещением.
