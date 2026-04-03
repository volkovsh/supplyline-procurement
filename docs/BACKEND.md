# SupplyLine — документация бэкенда

Обзор продуктовой идеи: [../CONCEPT.md](../CONCEPT.md).

## Архитектура

| Сервис | Maven-модуль | Порт по умолчанию | Назначение |
|--------|--------------|-------------------|------------|
| **supplyline-identity** | `user-service` | 8080 | JWT, профили участников (`/api/members`), UI (статика `/`) |
| **supplyline-requisitions** | `order-service` | 8081 | Заявки на снабжение (`/api/requisitions`) |

Инфраструктура (Docker Compose): два PostgreSQL (5432 / 5433), Redis, RabbitMQ, Kafka+Zookeeper.

---

## Веб-интерфейс (простой фронтенд)

Статические файлы лежат в `user-service/src/main/resources/static/`. Точка входа: **http://localhost:8080/** (или `/index.html`).

- Регистрация и вход бьют в **тот же origin** (`/api/auth/*`, `/api/members/*` с JWT в `localStorage`).
- Создание и просмотр заявок идут на **`http://localhost:8081`** (настраивается в начале скрипта страницы переменной `API_REQUISITIONS`; при необходимости перед подключением `index.html` можно задать `window.API_REQUISITIONS = 'https://...'`).

Интерфейс без сборщика: один HTML + встроенные CSS/JS.

---

## Сервис профилей и доступа (8080)

### База данных

- **PostgreSQL**, БД `users_db` (локально порт 5432).
- Схема создаётся **Flyway**: `user-service/src/main/resources/db/migration/`.
- Таблица `app_user` — учётные записи (email, хеш пароля, роль, имя).

### Кэш

- **Redis**: кэш профиля участника по id (`@Cacheable` / `@CachePut` на `UserService`).

### Очереди (RabbitMQ)

- Exchange: `supplyline.members` (topic).
- Routing key: `member.registered`.
- После успешной регистрации публикуется JSON-пейлоад: `memberId`, `email`, `role` — для CRM, писем, учётных систем.

### Аутентификация (JWT)

1. **Регистрация** `POST /api/auth/register` — без токена.
2. **Вход** `POST /api/auth/login` — без токена; ответ: `{ "token": "...", "type": "Bearer" }`.
3. Остальные защищённые методы: заголовок `Authorization: Bearer <token>`.

JWT подписывается HS256. Секрет и TTL:

```yaml
supplyline:
  jwt:
    secret: # минимум 256 бит для HS256
    expiration-ms: 86400000
```

В Docker секрет задавать через переменные окружения (Spring relaxed binding), например `SUPPLYLINE_JWT_SECRET`.

### Эндпоинты REST

| Метод | Путь | Auth | Описание |
|-------|------|------|----------|
| POST | `/api/auth/register` | нет | Регистрация; тело: `email`, `password`, `displayName?` |
| POST | `/api/auth/login` | нет | Вход; тело: `email`, `password` → JWT |
| GET | `/api/members/{id}` | JWT | Профиль участника по id |
| GET | `/api/members/search` | JWT | Query: `email?`, `role?` (JPA Specification) |
| GET | `/api/members/by-domain/{domain}` | JWT | Участники с доменом в email (QueryDSL) |
| GET | `/api/members/grouped-by-role` | JWT | `Map<роль, список профилей>` |
| GET | `/api/members/integrations/requisitions/{id}/webclient` | JWT | Прокси к сервису заявок через WebClient |
| GET | `/api/members/integrations/requisitions/{id}/resttemplate` | JWT | То же через RestTemplate |
| GET | `/api/members/integrations/requisitions/{id}/feign` | JWT | То же через OpenFeign |

Ошибка «email занят»: `400` + `{ "error": "..." }`.

### Примеры JSON

**Регистрация** `POST /api/auth/register`

```json
{
  "email": "ivan@company.ru",
  "password": "secretpass12",
  "displayName": "Иван"
}
```

Ответ `200`: тело как у профиля (`id`, `email`, `role`, `displayName`, `createdAt`).

**Вход** `POST /api/auth/login`

```json
{
  "email": "ivan@company.ru",
  "password": "secretpass12"
}
```

Ответ `200`:

```json
{
  "token": "<jwt>",
  "type": "Bearer"
}
```

**Профиль** `GET /api/members/1` с заголовком `Authorization: Bearer <jwt>`.

### Вызов сервиса заявок

Базовый URL задаётся конфигом:

```yaml
supplyline:
  requisitions:
    base-url: http://localhost:8081
```

В Compose: `SUPPLYLINE_REQUISITIONS_BASE_URL=http://order-service:8081`.

Интеграционные GET ходят на `GET {base-url}/api/requisitions/{id}`.

### OpenAPI

- UI: http://localhost:8080/swagger-ui.html  
- JSON: http://localhost:8080/v3/api-docs  

---

## Сервис заявок (8081)

### База данных

- **PostgreSQL**, БД `orders_db` (локально порт **5433**).
- Схема — **Liquibase**: `order-service/src/main/resources/db/changelog/`.
- Таблица `shop_order`: заявка (SKU в поле `product_code`, количество, сумма, статус, время).

### Kafka

- Топик: `supplyline.requisitions` (из `supplyline.kafka.topic`).
- При создании заявки в топик уходит JSON: `requisitionId`, `sku`, `quantity`, `status` — для склада, ERP, внешнего поставщика.
- `@KafkaListener` в том же сервисе логирует входящие сообщения (демо-потребитель).

### CORS

Для браузерного UI с порта **8080** разрешён cross-origin доступ к `/api/**` с `http://localhost:8080` и `http://127.0.0.1:8080`.

### Эндпоинты REST

| Метод | Путь | Auth | Описание |
|-------|------|------|----------|
| POST | `/api/requisitions` | нет* | Создать заявку; тело: `productCode`, `quantity`, `totalAmount` |
| GET | `/api/requisitions/{id}` | нет* | Заявка по id |
| GET | `/api/requisitions/stats/by-status` | нет* | Агрегация количества по статусам |

\* В продакшене сюда обычно добавляют API-key, mTLS или BFF с JWT.

**Создание заявки** `POST /api/requisitions`

```json
{
  "productCode": "CANC-A4-500",
  "quantity": 2,
  "totalAmount": 1200.00
}
```

Ответ `200`: `id`, `productCode`, `quantity`, `totalAmount`, `status`, `createdAt`.

### OpenAPI

- http://localhost:8081/swagger-ui.html  

---

## Сборка и тесты (Maven)

Из корня репозитория:

```bash
mvn clean verify
```

- Юнит-тесты: Surefire (`*Test.java`).
- Интеграция с Testcontainers: Failsafe (`*IT.java`), при отсутствии Docker тесты помечаются как пропущенные (`disabledWithoutDocker = true`).

---

## Docker Compose

```bash
docker compose up --build
```

Сервисы: `user-service`, `order-service`, Postgres ×2, Redis, RabbitMQ, Kafka, Zookeeper.

Порты хоста: 8080, 8081, 5432, 5433, 6379, 5672, 15672, 9092, 2181.

---

## Типовой сценарий через UI

1. Зарегистрироваться → при необходимости скопировать `id` из ответа.
2. Войти → JWT сохраняется в браузере.
3. «Загрузить профиль» с этим `id`.
4. «Создать заявку» → сервис заявок вернёт `id` строки.
5. «Показать заявку» по этому `id`.

Параллельно в RabbitMQ появится сообщение о регистрации, в Kafka — событие по заявке (см. логи `supplyline-requisitions`).

---

## Полезные ссылки

| Ресурс | URL |
|--------|-----|
| Веб-UI (простой фронт) | http://localhost:8080/ |
| Swagger identity | http://localhost:8080/swagger-ui.html |
| Swagger requisitions | http://localhost:8081/swagger-ui.html |
| RabbitMQ management | http://localhost:15672 (guest/guest) |
