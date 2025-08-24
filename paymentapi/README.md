# Payment API

REST API для системы платежей с JWT аутентификацией.

## Технологии

- Java 17
- Spring Boot 3.2.0
- Spring Security
- JWT
- MSSQL LocalDB
- Maven

## Запуск приложения

1. Убедитесь, что установлен MSSQL LocalDB
2. Создайте базу данных: `payment_db`
3. Запустите приложение:

```bash
mvn spring-boot:run


API Endpoints
Аутентификация
POST /api/auth/login - Вход в систему

POST /api/auth/logout - Выход из системы

Платежи
POST /api/payments - Совершить платеж

GET /api/payments/history - История платежей

GET /api/payments/balance - Текущий баланс

Тестовые пользователи
Логин: testuser, Пароль: password123

Логин: admin, Пароль: admin123