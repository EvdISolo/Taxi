# Проект: «Онлайн Мирный» (г. Мирный, Архангельская область)
Городской справочник услуг, свободных окон парикмахерских, биржа срочных поездок/попутчиков со встроенным чатом и расписание автобусов.

## Текущий стек и настройки
- **Язык и фреймворк:** Java 17, Spring Boot 4.x (сборка Gradle), Thymeleaf, Spring Security, Lombok.
- **База данных:** Файловая H2 (`jdbc:h2:file:./data/mirny_db`, `ddl-auto=update`).
- **Корневой пакет:** `com.example.OnlineMirniy`
- **Безопасность (`SecurityConfig`):** Админка (`/admin/**`) и консоль БД (`/h2-console/**`) закрыты паролем; публичные страницы (`/`, `/rides`, `/request/**`) и API (`/api/**`) открыты без авторизации; `SessionCreationPolicy.ALWAYS`.

## Структура проекта (что уже создано и работает)
1. **Сущности (`entity`):**
    - `Category` (`id`, `title`, `iconName`, `sortOrder`)
    - `Business` (`id`, `categoryId`, `name`, `description`, `phone`, `vkLink`, `whatsappLink`, `address`, `workHours`, `tags`, `freeSlotText`, `freeSlotUntil`, `isVip`, `isActive`, `createdAt`)
    - `Schedule` (`id`, `type` [BUS/TRAIN/EMERGENCY/INFO], `title`, `content`, `sortOrder`)
    - `ServiceRequest` (`id`, `categoryId`, `categoryTitle`, `role` [CLIENT/MASTER], `requestType` [RIDE/SERVICE], `routeDirection` [CITY/PLESETSK/INTERCITY], `title`, `details`, `price`, `contactPhone`, `deviceId`, `status` [OPEN/TAKEN], `takenByInfo`, `expiresAt`, `createdAt`)
    - `RequestMessage` (`id`, `requestId`, `senderName`, `senderRole` [CLIENT/DRIVER/SYSTEM], `text`, `createdAt`)

2. **Контроллеры (`controller`):**
    - `HomeController`: главная `/` (поиск услуг, фильтр `onlyFreeSlots`, категории, бытовые запросы, расписания) и отдельная страница поездок `/rides` (быстрая форма: адрес, цена с чипами, телефон, скрытый `deviceId`; фильтр по направлениям).
    - `RequestChatController`: страница заказа и встроенного чата `/request/{id}`, фоновый polling статуса и сообщений (`/api/v1/requests/{id}/status` и `/messages`), кнопка «Забрать заказ» (`/request/{id}/take` — переводит статус в `TAKEN`, скрывает заказ с общей доски и ставит автозакрытие через 15 минут), закрытие заказа автором (`/request/{id}/close` по проверке `deviceId`).
    - `CatalogController` и `ServiceRequestController`: REST API (`/api/v1/...`) для будущего мобильного приложения.
    - `AdminController`: веб-админка `/admin` (добавление/удаление заведений, быстрая кнопка «Окно на 3ч», управление категориями, добавление/редактирование расписаний `edit-schedule.html`, модерация запросов).

3. **HTML-шаблоны (`src/main/resources/templates`, все со вшитым локальным CSS):**
    - `index.html`, `rides.html`, `request-chat.html`, `admin.html`, `edit-schedule.html`.

## Что запланировано дальше (поэтапный план)
1. Звуковой радар новых заказов на доске `/rides` для водителей (фоновая проверка без перезагрузки).
2. Подготовка к выкладке на VPS (переключение на PostgreSQL, загрузка фото работ).
3. Разработка нативного Android-приложения на Java (Retrofit + MVVM) поверх готового REST API.
