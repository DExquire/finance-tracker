# Finance Tracker

Учёт личных финансов: доходы и расходы, баланс, норма сбережений (savings rate), фильтры и поиск по транзакциям, статистика по категориям и помесячная динамика (последние 6 месяцев). Fintech-дашборд во фронтенде.

**Стек:** Vue 3 · TypeScript · Pinia · Vite (frontend) + Java 17 · Spring Boot 3.3 · Spring Data JPA · REST (backend). БД: H2 (dev) либо PostgreSQL + Flyway (profile `postgres`).

**Архитектура backend:** слои controller → service (интерфейс + Impl) → repository, DTO-records + Bean Validation, маппер, глобальная обработка ошибок (единый JSON `ApiError`: `timestamp, status, error, message, path, fieldErrors`), пагинация (`PageResponse<T>` + Spring `Pageable`), документация OpenAPI (Swagger UI), **Spring Security + JWT** (роли ADMIN/USER, stateless Bearer-токены).

## Авторизация

Все эндпоинты `/api/transactions/**` защищены JWT. Чтение (`GET`) и запись (`POST/PUT`) доступны любому вошедшему пользователю (USER или ADMIN), удаление (`DELETE`) — только роли **ADMIN**. Публичны: `/api/auth/login`, Swagger и `/v3/api-docs`.

Демо-аккаунты (создаются при старте — dev: Java-сидер, postgres: Flyway `V3`, BCrypt-хеши):
- **admin / admin123** — полный доступ (создание/редактирование/удаление)
- **user / user123** — создание/редактирование, без удаления

Поток: `POST /api/auth/login { username, password }` → `{ token, username, role }`; токен шлётся в заголовке `Authorization: Bearer <token>`.

## API (кратко)

- `POST /api/auth/login` → `{ token, username, role }`
- `GET  /api/transactions` — фильтры `type, category, account, q, from, to`, пагинация `page` (0), `size` (20) → `PageResponse<TransactionResponse>` `{ content[], page, size, totalElements, totalPages }`; сортировка — дата убыв., id убыв.
- `GET  /api/transactions/{id}` → `TransactionResponse` (404 через обработчик)
- `POST /api/transactions` → 201 (USER/ADMIN)
- `PUT  /api/transactions/{id}` (USER/ADMIN)
- `DELETE /api/transactions/{id}` → 204 (только ADMIN)
- `GET  /api/transactions/stats` → `{ balance, income, expenses, savingsRate, byCategory[], monthly[] }`
  - `balance = income − expenses`, `savingsRate = (income − expenses) / income` (доля 0..1, 4 знака),
  - `byCategory` — только расходы, по убыванию суммы; `monthly` — последние 6 месяцев (YYYY-MM), хронологически.

Перечисления: `type` = `INCOME | EXPENSE`; `category` = `SALARY | FOOD | TRANSPORT | HOUSING | ENTERTAINMENT | HEALTH | SHOPPING | UTILITIES | OTHER`; `account` = `CHECKING | SAVINGS | CARD | CASH`. Суммы — положительная величина (знак определяется типом), дата — ISO `YYYY-MM-DD`.

## Быстрый старт через Docker (всё одной командой) ⭐

Нужен только Docker-движок — подойдёт **OrbStack** (drop-in замена Docker Desktop).
```bash
cd finance-tracker
docker compose up --build
```
Поднимутся **PostgreSQL + backend + frontend**. Открой **http://localhost:8094** и войди (`admin / admin123` или `user / user123`).
- Frontend (nginx): http://localhost:8094
- Backend API / Swagger: http://localhost:8085/swagger-ui.html
- PostgreSQL: host-порт `5436` → контейнер `5432`
- Остановить: `docker compose down` (добавь `-v`, чтобы стереть данные БД).

## Запуск вручную (dev)

Нужны **JDK 17+**, **Node 18+** и **Maven** (или открой `backend` в IntelliJ IDEA — он подтянет Maven сам). Открой два терминала.

### 1. Backend (Spring Boot, порт 8085)

**Вариант A — без БД (dev, in-memory H2):**
```bash
cd finance-tracker/backend
mvn spring-boot:run
```
По умолчанию активен профиль `dev`: H2 в памяти, данные засеиваются автоматически (`DataSeeder` — ~36 транзакций за 6 месяцев + аккаунты).
- REST API: http://localhost:8085/api/transactions
- Swagger UI: http://localhost:8085/swagger-ui.html
- H2-консоль: http://localhost:8085/h2-console

**Вариант B — PostgreSQL + Flyway (профиль `postgres`):**
```bash
# 1) поднять Postgres в контейнере (из папки finance-tracker)
cd finance-tracker
docker compose up -d db                    # контейнер finance-postgres на host-порту 5436

# 2) запустить backend на профиле postgres (из папки backend)
cd backend
SPRING_PROFILES_ACTIVE=postgres DB_PORT=5436 mvn spring-boot:run
```
Flyway сам создаст схему и засеет данные (`src/main/resources/db/migration`: `V1__schema`, `V2__seed_transactions`, `V3__seed_users`). Остановить БД: `docker compose down` (добавь `-v`, чтобы стереть том).

> Параметры подключения переопределяются переменными окружения: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`.

### 2. Frontend (Vite dev-server, порт 5177)
```bash
cd finance-tracker/frontend
npm install
npm run dev
```
Открой http://localhost:5177 — Vite проксирует `/api` на бэкенд (8085).

## Тесты
```bash
cd backend && mvn test
```
- `TransactionServiceImplTest` — модульные тесты бизнес-логики и статистики (Mockito).
- `TransactionControllerTest` — MockMvc + Spring Security (401/403/201/валидация).
- `PostgresIntegrationTest` — интеграционный на **реальном PostgreSQL** через Testcontainers (проверяет Flyway-миграции и сид). Требует запущенного Docker.

## CI
`.github/workflows/ci-finance.yml` — на push/PR гоняет тесты бэкенда (`mvn -f backend/pom.xml verify`, с Docker для Testcontainers) и сборку фронтенда (`npm ci && npm run build`).

## Сборка production
```bash
cd backend  && mvn clean package     # jar в target/
cd frontend && npm run build         # статика в dist/
```
