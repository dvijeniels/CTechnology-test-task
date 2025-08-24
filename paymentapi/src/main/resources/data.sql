DELETE FROM payments;
DELETE FROM users;

INSERT INTO users (username, password, balance) VALUES 
('testuser', '$2a$10$rS6oJ.7Q5q5V5V5V5V5V5O5e5e5e5e5e5e5e5e5e5e5e5e5e5e5e5e', 8.00),
('admin', '$2a$10$rS6oJ.7Q5q5V5V5V5V5V5O5e5e5e5e5e5e5e5e5e5e5e5e5e5e5e', 8.00);

-- Пароль для обоих: password123