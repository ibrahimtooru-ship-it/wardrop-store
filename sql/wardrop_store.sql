-- База данных финального проекта Wardrop (продолжение Online Clothing Store)
SET NAMES utf8mb4;
DROP DATABASE IF EXISTS wardrop_store;
CREATE DATABASE wardrop_store CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wardrop_store;

-- Пользователи: Admin и Customer (наследники User из первого проекта)
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash CHAR(64)     NOT NULL,
    salt          CHAR(32)     NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL CHECK (role IN ('ADMIN', 'CUSTOMER')),
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Товары: одна таблица для всех наследников Product (TShirt, Jeans, Jacket, Hoodie)
CREATE TABLE products (
    product_id  INT AUTO_INCREMENT PRIMARY KEY,
    type        VARCHAR(10)    NOT NULL CHECK (type IN ('TSHIRT', 'JEANS', 'JACKET', 'HOODIE')),
    name        VARCHAR(100)   NOT NULL,
    size        VARCHAR(10)    NOT NULL,
    price       DECIMAL(10, 2) NOT NULL CHECK (price > 0),
    stock       INT            NOT NULL DEFAULT 0 CHECK (stock >= 0),
    long_sleeve BOOLEAN        NULL,   -- TShirt
    fit         VARCHAR(20)    NULL,   -- Jeans
    waterproof  BOOLEAN        NULL,   -- Jacket
    has_hood    BOOLEAN        NULL    -- Hoodie
);

-- Заказы (Order + OrderDetails)
CREATE TABLE orders (
    order_id      INT AUTO_INCREMENT PRIMARY KEY,
    customer_id   INT            NOT NULL,
    created_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    address       VARCHAR(200)   NOT NULL,
    phone         VARCHAR(20)    NOT NULL,
    status        VARCHAR(10)    NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'PAID', 'CANCELLED')),
    discount_rate DECIMAL(4, 2)  NOT NULL DEFAULT 0,
    FOREIGN KEY (customer_id) REFERENCES users (user_id) ON DELETE RESTRICT
);

-- Позиции заказа (CartItem внутри Order)
CREATE TABLE order_items (
    order_id   INT            NOT NULL,
    product_id INT            NOT NULL,
    quantity   INT            NOT NULL CHECK (quantity > 0),
    price      DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (order_id, product_id),
    FOREIGN KEY (order_id) REFERENCES orders (order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE RESTRICT
);

-- Оплаты (Payment). Номер карты целиком НЕ хранится, только последние 4 цифры
CREATE TABLE payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id   INT            NOT NULL UNIQUE,
    amount     DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    method     VARCHAR(10)    NOT NULL CHECK (method IN ('CARD', 'CASH')),
    card_last4 CHAR(4)        NULL,
    paid_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders (order_id) ON DELETE CASCADE
);

CREATE INDEX idx_products_type ON products (type);
CREATE INDEX idx_orders_customer ON orders (customer_id);

-- Демо-пользователи (пароли хранятся как SHA-256 с солью):
-- admin / admin123,  aigerim / aigerim123,  daniyar / daniyar123
INSERT INTO users (username, password_hash, salt, full_name, role) VALUES
('admin',   '3b41e910ddd79331a2d9b9259e2703a74811b20cac74d5c520b7f29a1f83c3bb', '60f67f67558b2945f3453e0c22e077cd', 'Администратор Wardrop', 'ADMIN'),
('aigerim', '633f9fa9758eb917833bcaa74da783720b94c927c1521b29e8098b69004fda57', '8d6b32ccb578a70623ab7171b46834f0', 'Айгерим Сапарова',      'CUSTOMER'),
('daniyar', 'bdfdb34c89c9528849e952c7eca9caf0616c1c1baa8c062c10a6c27515fadeff', 'fbc335cb60d8af9d8b14d15913e61f57', 'Данияр Ермеков',        'CUSTOMER');

INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood) VALUES
('TSHIRT', 'Футболка Graffiti',    'M',  9990,  40, FALSE, NULL,      NULL,  NULL),
('TSHIRT', 'Лонгслив Basic',       'L',  11990, 25, TRUE,  NULL,      NULL,  NULL),
('JEANS',  'Карго Wide Leg',       'M',  19990, 20, NULL,  'wide',    NULL,  NULL),
('JEANS',  'Джинсы Slim Blue',     '32', 22990, 15, NULL,  'slim',    NULL,  NULL),
('JACKET', 'Бомбер Street Green',  'XL', 39990, 8,  NULL,  NULL,      FALSE, NULL),
('JACKET', 'Ветровка Wardrop',     'L',  29990, 4,  NULL,  NULL,      TRUE,  NULL),
('HOODIE', 'Худи Oversize Black',  'L',  24990, 15, NULL,  NULL,      NULL,  TRUE),
('HOODIE', 'Свитшот Basic Grey',   'M',  21990, 3,  NULL,  NULL,      NULL,  FALSE);

INSERT INTO orders (customer_id, address, phone, status, discount_rate) VALUES
(2, 'Алматы, пр. Абая 52, кв. 14',       '+77011112233', 'PAID', 0.05),
(3, 'Астана, ул. Кенесары 40',           '+77024445566', 'NEW',  0.05);

INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(1, 7, 1, 24990),
(1, 1, 2, 9990),
(2, 3, 1, 19990);

INSERT INTO payments (order_id, amount, method, card_last4) VALUES
(1, 42721.50, 'CARD', '4242');
