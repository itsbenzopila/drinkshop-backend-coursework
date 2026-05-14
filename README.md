# drinkshop-backend

Сервер для курсовой работы «Клиент-серверное мобильное приложение интернет-магазина напитков» по дисциплине **Разработка клиент-серверных мобильных приложений**.

Бэкенд написан на **Ktor 3.0** в архитектуре **Clean Architecture**.

## Стек

| Слой | Технология |
|---|---|
| Server engine | Ktor 3.0 |
| Язык | Kotlin 2.0.21 (JVM 17) |
| База данных | PostgreSQL 16 |
| Авторизация | Firebase Auth |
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
## Лицензия

Учебный проект (курсовая работа).
