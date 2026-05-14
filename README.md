# drinkshop-backend

REST API для курсовой работы «Магазин напитков» по дисциплине **Разработка клиент-серверных мобильных приложений**.

Бэкенд написан на **Ktor 3.0** + **Kotlin 2.0** в архитектуре **Clean Architecture + Vertical Slice**, как в практических работах 4–6 курса.

## Стек

| Слой | Технология |
|---|---|
| Server engine | Ktor 3.0 (Netty) |
| Язык | Kotlin 2.0.21 (JVM 17) |
| База данных | PostgreSQL 16 |
| ORM | JetBrains Exposed 0.55 (DSL) |
| Пул соединений | HikariCP 6.0 |
| Сериализация | kotlinx.serialization (JSON) |
| Авторизация | Firebase Auth (клиент) + Firebase Admin SDK 9.4 (бэк) |
| Логирование | Logback 1.5 |
| DI | Ручной Service Locator (`AppContainer`) |

## Архитектура

```
src/main/kotlin/com/itsbenzopila/drinkshop/
├── Application.kt                — точка входа (EngineMain)
├── di/AppModule.kt               — ручной DI-контейнер
├── plugins/                       — Ktor-плагины
│   ├── Serialization.kt          — kotlinx-json + ContentNegotiation
│   ├── HTTP.kt                   — CallLogging, CORS, DefaultHeaders
│   ├── StatusPages.kt            — маппинг DomainException → HTTP-коды
│   └── Security.kt               — Firebase Authentication provider
├── routing/                       — REST-эндпоинты
│   ├── RootRoutes.kt             — собирает /api/v1
│   ├── AuthRoutes.kt             — POST /auth/sync
│   ├── UserRoutes.kt             — GET/PATCH /users/me
│   ├── CatalogRoutes.kt          — GET /categories, /drinks
│   ├── CartRoutes.kt             — GET/POST/PATCH/DELETE /cart
│   └── OrderRoutes.kt            — GET/POST /orders
├── presentation/dto/              — DTO + мапперы доменных моделей в JSON
├── domain/                        — чистый Kotlin, без Ktor / Exposed
│   ├── model/                    — User, Category, Drink, Cart, Order
│   ├── repository/               — интерфейсы репозиториев
│   └── usecase/                  — бизнес-сценарии
├── data/
│   ├── database/
│   │   ├── DatabaseFactory.kt   — HikariCP + Exposed init
│   │   ├── tables/Tables.kt     — Exposed-таблицы
│   │   └── seed/CatalogSeeder.kt — стартовое наполнение каталога
│   └── repository/               — реализации репозиториев
├── security/FirebaseAuthProvider.kt — кастомный Ktor Authentication
├── services/LoyaltyService.kt    — бальная система
└── exception/DomainException.kt  — типы бизнес-ошибок
```

## Схема БД

| Таблица | Назначение |
|---|---|
| `users` | Пользователи: связь с Firebase по `firebase_uid`, поле `bonus_points` (бальная система) |
| `categories` | Категории напитков |
| `drinks` | Карточки напитков |
| `cart_items` | Корзина пользователя (unique по user_id × drink_id) |
| `orders` | Оформленные заказы |
| `order_items` | Позиции заказа с ценой на момент покупки |

Таблицы создаются автоматически через `SchemaUtils.create(...)` при первом запуске.

## Бальная система

Реализована в `LoyaltyService`:

- **Начисление:** 10 баллов за каждые полные 100 ₽ суммы заказа (до списания).
- **Списание:** не более **30 %** от суммы заказа, 1 балл = 1 ₽.

Логика в `PlaceOrderUseCase`: атомарно создаёт заказ, списывает потраченные баллы, начисляет заработанные и очищает корзину.

## REST API

Базовый URL: `http://localhost:8080/api/v1`. Все защищённые эндпоинты требуют заголовок `Authorization: Bearer <Firebase ID-token>`.

### Публичные

| Метод | Путь | Описание |
|---|---|---|
| `GET` | `/categories` | Список категорий |
| `GET` | `/drinks?categoryId=<id>` | Список напитков (опц. фильтр по категории) |
| `GET` | `/drinks/{id}` | Карточка напитка |
| `GET` | `/health` | Healthcheck |

### Защищённые (Firebase Bearer)

| Метод | Путь | Описание |
|---|---|---|
| `POST` | `/auth/sync` | После клиентского логина — создать/обновить запись в `users` |
| `GET` | `/users/me` | Профиль текущего пользователя + `bonusPoints` |
| `PATCH` | `/users/me` | Обновить fullName / phone |
| `GET` | `/cart` | Текущая корзина с подытогом |
| `POST` | `/cart/items` | Добавить напиток (`{drinkId, quantity}`) |
| `PATCH` | `/cart/items/{id}` | Изменить количество |
| `DELETE` | `/cart/items/{id}` | Удалить из корзины |
| `GET` | `/orders` | История заказов |
| `GET` | `/orders/{id}` | Конкретный заказ |
| `POST` | `/orders` | Оформить заказ (`{pointsToSpend: 0}`) |

## Локальный запуск

### 1. Поднять PostgreSQL

```bash
docker compose up -d
```

Контейнер `drinkshop-postgres` поднимется на `localhost:5432` (db/user/pass = `drinkshop`).

### 2. Положить Firebase service account JSON

Сервисный JSON Firebase Admin SDK **не пушится в git** (`.gitignore`). Положи свой файл по пути:

```
src/main/resources/firebase-service-account.json
```

или переопредели через переменную окружения:

```bash
export FIREBASE_CREDENTIALS_PATH=/абсолютный/путь/к/firebase-adminsdk.json
```

Project ID по умолчанию — `android-drinkshop`. Можно переопределить через `FIREBASE_PROJECT_ID`.

### 3. Запустить

```bash
./gradlew run
```

Сервер слушает `:8080`. При первом старте создаёт таблицы и наполняет каталог демо-напитками.

## Конфигурация (переменные окружения)

| Переменная | По умолчанию | Назначение |
|---|---|---|
| `PORT` | `8080` | HTTP-порт |
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/drinkshop` | JDBC URL |
| `DATABASE_USER` | `drinkshop` | Пользователь БД |
| `DATABASE_PASSWORD` | `drinkshop` | Пароль БД |
| `FIREBASE_PROJECT_ID` | `android-drinkshop` | Project ID Firebase |
| `FIREBASE_CREDENTIALS_PATH` | `src/main/resources/firebase-service-account.json` | Путь к Admin SDK JSON |

## Лицензия

Учебный проект (курсовая работа).
