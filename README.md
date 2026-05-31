# Reminder Backend REST API

Backend-приложение на Java Spring Boot для управления напоминаниями пользователя после OAuth2/JWT-авторизации.

## Что реализовано

- Java 21, Spring Boot, Maven
- REST API `/api/v1/**`
- Spring Security OAuth2 Resource Server с JWT
- PostgreSQL + Hibernate/JPA
- Liquibase-миграции с `ON DELETE CASCADE` и `ON UPDATE CASCADE`
- Quartz для одноразового планирования напоминаний
- Уведомления на email и Telegram
- Профиль пользователя с email и Telegram chat id
- Поиск, сортировка, фильтрация и пагинация
- Dockerfile и `docker-compose.yml`
- Интеграционные API-тесты через MockMvc + Testcontainers PostgreSQL

## Быстрый запуск

```bash
docker compose up --build
```

Сервисы:

- API: `http://localhost:8080`
- Keycloak: `http://localhost:8081`
- MailHog UI: `http://localhost:8025`
- PostgreSQL: `localhost:5432`

Keycloak dev-данные:

- realm: `reminder`
- client: `reminder-cli`
- user: `demo`
- password: `demo`

Получить access token:

```bash
curl -X POST 'http://localhost:8081/realms/reminder/protocol/openid-connect/token' \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'client_id=reminder-cli' \
  -d 'grant_type=password' \
  -d 'username=demo' \
  -d 'password=demo'
```

Сохраните `access_token` и передавайте его в запросах:

```bash
-H "Authorization: Bearer <access_token>"
```

## API

### Профиль пользователя

```http
GET /api/v1/profile
PUT /api/v1/profile
```

Пример тела для обновления профиля:

```json
{
  "email": "user@example.com",
  "telegramChatId": "123456789"
}
```

### Создать напоминание

```http
POST /api/v1/reminder/create
```

```json
{
  "title": "Позвонить клиенту",
  "description": "Обсудить запуск рекламной кампании",
  "remind": "2026-05-20T15:30:00"
}
```

### Получить напоминание

```http
GET /api/v1/reminder/{id}
```

### Редактировать напоминание

```http
PUT /api/v1/reminder/{id}
PUT /api/v1/reminder/edit/{id}
```

### Удалить напоминание

```http
DELETE /api/v1/reminder/delete/{id}
DELETE /api/v1/reminder/delete?id={id}
```

### Список с пагинацией, поиском, фильтром и сортировкой

```http
GET /api/v1/list?current=0&total=20&search=клиент&date=2026-05-20&time=15:30&sortBy=date&direction=asc
```

Параметры:

- `current` — номер страницы, начиная с `0`
- `total` — размер страницы, максимум `100`
- `search` — поиск по названию, описанию и ISO-представлению даты/времени
- `date` — фильтр по дате, формат `YYYY-MM-DD`
- `time` — фильтр по времени, формат `HH:mm`
- `sortBy` — `name`, `title`, `date`, `time`
- `direction` — `asc`, `desc`

### Виртуальные API из постановки

```http
GET /api/v1/sort?by=name|date|time&direction=asc
GET /api/v1/filtr?date=2026-05-20&time=15:30
GET /api/v1/filter?date=2026-05-20&time=15:30
GET /api/v1/reminder/search?q=текст
```

## Telegram

В `docker-compose.yml` замените:

```yaml
TELEGRAM_BOT_TOKEN: change-me
```

на токен вашего Telegram-бота. В профиль пользователя нужно записать `telegramChatId`.

## Email

По умолчанию используется MailHog:

- SMTP: `mailhog:1025`
- UI: `http://localhost:8025`

Для реальной почты задайте переменные окружения:

```yaml
MAIL_HOST: smtp.example.com
MAIL_PORT: 587
MAIL_USERNAME: username
MAIL_PASSWORD: password
MAIL_SMTP_AUTH: true
MAIL_SMTP_STARTTLS: true
```

## Тесты

```bash
mvn test
```

Тесты используют Testcontainers PostgreSQL, поэтому нужен запущенный Docker.

## Структура

```text
src/main/java/com/example/reminder
├── config          # Security и application properties
├── controller      # REST API
├── domain          # JPA entities
├── dto             # request/response DTO
├── exception       # error handling
├── job             # Quartz job
├── notification    # email/telegram notifications
├── repository      # Spring Data и кастомный поиск
└── service         # бизнес-логика
```

## Замечания по реализации

- Пользователь в БД создаётся автоматически по `sub` из JWT.
- Пользователь видит только свои напоминания.
- При создании/редактировании напоминания Quartz пересоздаёт одноразовую задачу.
- При удалении напоминания Quartz-задача также удаляется.
- При старте приложения будущие напоминания перепланируются.
- Время `remind` хранится как `timestamp`; приложение интерпретирует `LocalDateTime` в системной timezone контейнера.
