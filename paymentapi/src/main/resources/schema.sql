-- Таблица пользователей
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    balance DECIMAL(19,4) NOT NULL DEFAULT 8.00
);

-- Таблица платежей
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    amount DECIMAL(19,4) NOT NULL,
    timestamp TIMESTAMP NOT NULL,
    balance_after DECIMAL(19,4) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Таблица недействительных токенов
CREATE TABLE IF NOT EXISTS invalidated_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    token VARCHAR(500) UNIQUE NOT NULL,
    invalidated_at TIMESTAMP NOT NULL,
    expiration_date TIMESTAMP NOT NULL
);

-- Таблица попыток входа
CREATE TABLE IF NOT EXISTS login_attempts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ip_address VARCHAR(45) NOT NULL,
    username VARCHAR(50) NOT NULL,
    attempt_time TIMESTAMP NOT NULL,
    successful BOOLEAN NOT NULL
);