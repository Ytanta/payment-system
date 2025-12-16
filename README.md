# Payment System — Система приема платежей с бронированиями

Production-ready микросервис на **Kotlin + Spring Boot** для регистрации бронирований, оплаты через два замоканных платежных провайдера (Россия / Международный), проверки статусов и административного интерфейса.

---

## Функционал

* Регистрация бронирования → возвращает уникальный токен для оплаты
* Оплата по токену с данными карты
* Автоматический выбор провайдера в зависимости от страны (RU → быстрый российский, другие → международный с задержками)
* Статусы бронирования: `NEW`, `PAID`, `CANCELED`
* Статусы платежа: `PENDING`, `SUCCESS`, `FAILED`
* Проверка статуса бронирования и платежа (клиент видит только свои)
* Отмена неоплаченного бронирования
* Административное API для просмотра всех бронирований и платежей (только роль `ADMIN`)
* Фоновая задача: каждые 5 минут проверяет статусы `PENDING`-платежей у провайдеров и обновляет данные
* Полная документация API через Swagger UI
* Хранение данных в MongoDB

---

## Технологии

* Kotlin 1.9+
* Spring Boot 3.2+
* Spring Data MongoDB
* Spring Security
* Spring Scheduling
* Springdoc OpenAPI (Swagger)
* Docker Compose (для MongoDB)

---

## Структура проекта

```text
payment-system/
├── build.gradle.kts
├── settings.gradle.kts
├── docker-compose.yml
├── README.md
└── src/
    └── main/
        ├── kotlin/
        │   └── com/example/paymentsystem/
        │       ├── Application.kt
        │       ├── config/
        │       │   ├── SecurityConfig.kt
        │       │   └── SwaggerConfig.kt
        │       ├── controller/       # Public и Admin контроллеры
        │       ├── dto/              # DTO для запросов/ответов
        │       ├── model/            # Booking, Payment, enum'ы статусов
        │       ├── provider/         # Мок-провайдеры (RussianProvider, InternationalProvider)
        │       ├── repository/       # Mongo репозитории
        │       ├── service/          # BookingService, PaymentService, PaymentProviderService
        │       └── scheduler/        # Фоновая задача проверки платежей
        └── resources/
            └── application.yml
```

---

## Быстрый запуск

### 1. Поднять MongoDB

```bash
docker-compose up -d
```

MongoDB будет доступна на `localhost:27017`.

---

### 2. Запустить приложение

```bash
./gradlew bootRun
```

Или через IntelliJ IDEA / любую IDE.

Приложение стартует на:

```
http://localhost:8080
```

---

### 3. Swagger UI

Открыть документацию и тестировать API:

```
http://localhost:8080/swagger-ui.html
```

Доступны группы:

* **public** — публичные эндпоинты (регистрация брони, оплата, статус, отмена)
* **admin** — административные эндпоинты (требуют роль `ADMIN`)

---

## Примеры запросов

### Создать бронирование

`POST /api/public/bookings`

```json
{
  "amount": 2500.00,
  "countryCode": "RU",
  "description": "Отель в Москве"
}
```

Ответ содержит `token` — используйте его для оплаты.

---

### Оплатить

`POST /api/payments`

```json
{
  "token": "полученный_токен",
  "cardNumber": "4111111111111111",
  "countryCode": "RU"
}
```

---

### Проверить статус бронирования

`GET /api/public/bookings/token/{token}`

---

### Проверить статус платежа по ID бронирования

`GET /api/payments/booking/{bookingId}`

---

### Админ: все бронирования

`GET /api/admin/bookings`

---

### Админ: все платежи

`GET /api/admin/payments`

---

## Авторизация

* Доступ к своим бронированиям проверяется по `userId` из `SecurityContext`
* Предполагается JWT или Basic Auth
* Для демо можно:

    * захардкодить пользователя в `SecurityConfig`
    * или использовать `InMemoryUserDetailsManager`

Административные эндпоинты доступны только пользователям с ролью `ADMIN`.

---

## Фоновая проверка статусов

`PaymentScheduler`:

```kotlin
@Scheduled(fixedRate = 300000) // каждые 5 минут
fun checkPendingPayments()
```

* Автоматически опрашивает провайдеры для всех платежей со статусом `PENDING`
* Международный провайдер эмулирует задержки
* Российский провайдер отвечает почти сразу

---

## Замечания по реализации

* В демо-версии внешний ID платежа хранится в статических `Map` в `PaymentService`
* В production рекомендуется добавить поле:

```kotlin
providerPaymentId: String?
```

и сохранять его в MongoDB

---

## Дальнейшее развитие

* Полноценная JWT-авторизация с регистрацией пользователей
* Unit- и integration-тесты
* Webhook-имитация от провайдеров
* Actuator + Micrometer для мониторинга
* Логирование платежей

---

Готово к запуску и расширению. Удачной разработки! 🚀
