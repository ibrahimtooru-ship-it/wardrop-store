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

-- =====================================================================
-- ДЕМО-данные: вымышленные покупатели, товары и заказы.
-- Пароль всех покупателей ниже: demo1234
-- =====================================================================

-- ===== Покупатели =====
INSERT IGNORE INTO users (username, password_hash, salt, full_name, role, created_at) VALUES
('aruzhan', '046b01abb9c0137546f6b546a4d29a782e4d6971aae862aac42f32a79a4d0e19', '63e651a0ca7aae52cb7674b434c88baf', 'Аружан Касымова', 'CUSTOMER', '2026-09-03 10:15:00'),
('nurlan', '71012c705413ba6020dafc322095466ef7e7b927759fa923c6272b20034fdb42', 'cdaf28b8fdacaa1ab190d50b11c64ab3', 'Нурлан Ахметов', 'CUSTOMER', '2026-09-07 11:15:00'),
('dana', '31d61537343968c32dae263afa53842ff79b289c52096640a5ca35ab794a3849', 'e7eba56154ac091db33aa3380e6fbfae', 'Дана Оспанова', 'CUSTOMER', '2026-09-11 12:15:00'),
('timur', '2d5ae1e02c06960f9b7ababd1211d9360b8f2d85c4ff011ff4c62401e1741f84', '7bb3b14af601ad28c00a4003d824d167', 'Тимур Жумабаев', 'CUSTOMER', '2026-09-15 13:15:00'),
('madina', '93d7107c5010931c9cb5b014aed16d0c347da395cb290e63f340e53c95efc932', 'a55ea09b3f945e5c54fa0158c7af79ec', 'Мадина Сейтова', 'CUSTOMER', '2026-09-19 14:15:00'),
('arman', 'e4162faccc1ad66ef65fed22d9bac26bd13e8bc7b74db95a5ec4e4f58c5b820c', 'dc2fe0d8e3ba64490875e334b776922d', 'Арман Бекенов', 'CUSTOMER', '2026-09-23 15:15:00'),
('kamila', '847b925ebaa4d3e9cec2f879674414fe4cd62cc8df42422c41985b605dac4dae', 'c9243421b3a6f09ba459f89051c03039', 'Камила Ибраева', 'CUSTOMER', '2026-10-03 16:15:00'),
('ruslan', 'ae68c80a585cd07a4650b18a0aca46c932fe88bfea9213425ef2224e4b6d559f', '8b03220fb99984ca0cb899187f6e8025', 'Руслан Ким', 'CUSTOMER', '2026-10-07 17:15:00'),
('zhanel', 'a98e5fa94a79f098a5a87ce39b1f8d9190cabf52e1eefbe177dd6aa0e919d070', '68f15a91dda410ef5f5b4535430e4391', 'Жанель Абдрахманова', 'CUSTOMER', '2026-10-11 18:15:00'),
('sanzhar', '79cd913ede1f4ad8fe1e15f992ab5ec6652efedfecba69ae288e025288b043ba', 'd8ebed4b224d8e40e623a8fd93336dd0', 'Санжар Тулегенов', 'CUSTOMER', '2026-10-15 10:15:00'),
('alina', '885f046180cbe391cba9a0f063d10db6ba9d49ba25095180941c85a69e8d38ca', '4eb64ae6f572c6d35957223e6b214ca4', 'Алина Петрова', 'CUSTOMER', '2026-10-19 11:15:00'),
('yerbol', 'a44cc88b2e43397528e4d27b6e94acab552c4ad31be0c6ede189070daacbc006', '7b70179cc671b469638358165f9240a2', 'Ербол Мукашев', 'CUSTOMER', '2026-10-23 12:15:00'),
('asel', '841cdff19591c1eb166a38352d19c8a79b96b35170bf7447166fd1bb0fe3cb36', '5c6ec67772b473706903a0d18bef1704', 'Асель Нургалиева', 'CUSTOMER', '2026-11-03 13:15:00'),
('dias', '60f6946fb48692d750149acbf5151ff94497f6dcdd57a766c3fc8922d970be22', '299227e3b3d912354098b0a861e4ba73', 'Диас Кенжебеков', 'CUSTOMER', '2026-11-07 14:15:00'),
('inkar', 'acf109a512889754285d8465ca5e0c17db740d59b6fd51b504a59415065481f8', '79b270ffb5119d0f17aef6fc63271a0d', 'Инкар Смагулова', 'CUSTOMER', '2026-11-11 15:15:00');

-- ===== Товары (добавляются, если такого названия и размера ещё нет) =====
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Basic White', 'S', 7990, 39, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Basic White' AND size = 'S');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Basic White', 'M', 7990, 13, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Basic White' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Basic White', 'L', 7990, 30, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Basic White' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Basic White', 'XL', 7990, 27, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Basic White' AND size = 'XL');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Basic Black', 'S', 7990, 2, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Basic Black' AND size = 'S');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Basic Black', 'M', 7990, 30, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Basic Black' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Basic Black', 'L', 7990, 38, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Basic Black' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Basic Black', 'XL', 7990, 20, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Basic Black' AND size = 'XL');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Oversize Sand', 'M', 10990, 8, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Oversize Sand' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Oversize Sand', 'L', 10990, 9, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Oversize Sand' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Oversize Sand', 'XL', 10990, 21, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Oversize Sand' AND size = 'XL');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Almaty Mountains', 'S', 11990, 31, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Almaty Mountains' AND size = 'S');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Almaty Mountains', 'M', 11990, 29, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Almaty Mountains' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Almaty Mountains', 'L', 11990, 25, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Almaty Mountains' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Лонгслив Striped', 'S', 12990, 33, 1, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Лонгслив Striped' AND size = 'S');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Лонгслив Striped', 'M', 12990, 18, 1, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Лонгслив Striped' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Лонгслив Striped', 'L', 12990, 3, 1, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Лонгслив Striped' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Лонгслив Rib Grey', 'M', 13490, 35, 1, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Лонгслив Rib Grey' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Лонгслив Rib Grey', 'L', 13490, 11, 1, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Лонгслив Rib Grey' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Polo Navy', 'M', 14990, 29, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Polo Navy' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Polo Navy', 'L', 14990, 17, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Polo Navy' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'TSHIRT', 'Футболка Polo Navy', 'XL', 14990, 42, 0, NULL, NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Футболка Polo Navy' AND size = 'XL');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Джинсы Straight Indigo', '30', 21990, 15, NULL, 'straight', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсы Straight Indigo' AND size = '30');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Джинсы Straight Indigo', '32', 21990, 10, NULL, 'straight', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсы Straight Indigo' AND size = '32');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Джинсы Straight Indigo', '34', 21990, 13, NULL, 'straight', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсы Straight Indigo' AND size = '34');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Джинсы Regular Black', '30', 20990, 19, NULL, 'regular', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсы Regular Black' AND size = '30');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Джинсы Regular Black', '32', 20990, 29, NULL, 'regular', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсы Regular Black' AND size = '32');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Джинсы Regular Black', '34', 20990, 12, NULL, 'regular', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсы Regular Black' AND size = '34');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Джинсы Regular Black', '36', 20990, 0, NULL, 'regular', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсы Regular Black' AND size = '36');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Джинсы Wide Light Blue', '28', 24990, 28, NULL, 'wide', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсы Wide Light Blue' AND size = '28');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Джинсы Wide Light Blue', '30', 24990, 16, NULL, 'wide', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсы Wide Light Blue' AND size = '30');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Джинсы Wide Light Blue', '32', 24990, 26, NULL, 'wide', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсы Wide Light Blue' AND size = '32');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Карго Utility Khaki', 'M', 23990, 23, NULL, 'wide', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Карго Utility Khaki' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Карго Utility Khaki', 'L', 23990, 20, NULL, 'wide', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Карго Utility Khaki' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Карго Utility Khaki', 'XL', 23990, 30, NULL, 'wide', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Карго Utility Khaki' AND size = 'XL');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Чиносы Beige', '30', 18990, 38, NULL, 'regular', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Чиносы Beige' AND size = '30');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Чиносы Beige', '32', 18990, 12, NULL, 'regular', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Чиносы Beige' AND size = '32');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JEANS', 'Чиносы Beige', '34', 18990, 39, NULL, 'regular', NULL, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Чиносы Beige' AND size = '34');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Пуховик Winter Pro', 'M', 74990, 9, NULL, NULL, 1, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Пуховик Winter Pro' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Пуховик Winter Pro', 'L', 74990, 12, NULL, NULL, 1, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Пуховик Winter Pro' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Пуховик Winter Pro', 'XL', 74990, 4, NULL, NULL, 1, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Пуховик Winter Pro' AND size = 'XL');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Парка Urban Olive', 'M', 59990, 17, NULL, NULL, 1, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Парка Urban Olive' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Парка Urban Olive', 'L', 59990, 22, NULL, NULL, 1, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Парка Urban Olive' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Джинсовая куртка Classic', 'S', 32990, 40, NULL, NULL, 0, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсовая куртка Classic' AND size = 'S');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Джинсовая куртка Classic', 'M', 32990, 37, NULL, NULL, 0, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсовая куртка Classic' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Джинсовая куртка Classic', 'L', 32990, 41, NULL, NULL, 0, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Джинсовая куртка Classic' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Тренч City Beige', 'S', 54990, 10, NULL, NULL, 1, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Тренч City Beige' AND size = 'S');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Тренч City Beige', 'M', 54990, 33, NULL, NULL, 1, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Тренч City Beige' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Бомбер Varsity Navy', 'M', 42990, 8, NULL, NULL, 0, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Бомбер Varsity Navy' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Бомбер Varsity Navy', 'L', 42990, 10, NULL, NULL, 0, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Бомбер Varsity Navy' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Жилет Puffer Black', 'M', 29990, 12, NULL, NULL, 0, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Жилет Puffer Black' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Жилет Puffer Black', 'L', 29990, 1, NULL, NULL, 0, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Жилет Puffer Black' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'JACKET', 'Жилет Puffer Black', 'XL', 29990, 25, NULL, NULL, 0, NULL FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Жилет Puffer Black' AND size = 'XL');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Basic Grey', 'S', 19990, 31, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Basic Grey' AND size = 'S');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Basic Grey', 'M', 19990, 44, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Basic Grey' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Basic Grey', 'L', 19990, 27, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Basic Grey' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Basic Grey', 'XL', 19990, 37, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Basic Grey' AND size = 'XL');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Zip Black', 'M', 24990, 13, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Zip Black' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Zip Black', 'L', 24990, 40, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Zip Black' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Zip Black', 'XL', 24990, 4, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Zip Black' AND size = 'XL');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Cropped Lilac', 'XS', 18990, 20, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Cropped Lilac' AND size = 'XS');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Cropped Lilac', 'S', 18990, 19, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Cropped Lilac' AND size = 'S');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Cropped Lilac', 'M', 18990, 19, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Cropped Lilac' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Свитшот Logo Green', 'S', 20990, 43, NULL, NULL, NULL, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Свитшот Logo Green' AND size = 'S');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Свитшот Logo Green', 'M', 20990, 35, NULL, NULL, NULL, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Свитшот Logo Green' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Свитшот Logo Green', 'L', 20990, 9, NULL, NULL, NULL, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Свитшот Logo Green' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Свитшот Fleece Cream', 'M', 22990, 45, NULL, NULL, NULL, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Свитшот Fleece Cream' AND size = 'M');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Свитшот Fleece Cream', 'L', 22990, 14, NULL, NULL, NULL, 0 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Свитшот Fleece Cream' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Heavy Brown', 'L', 27990, 10, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Heavy Brown' AND size = 'L');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Heavy Brown', 'XL', 27990, 18, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Heavy Brown' AND size = 'XL');
INSERT INTO products (type, name, size, price, stock, long_sleeve, fit, waterproof, has_hood)
SELECT 'HOODIE', 'Худи Heavy Brown', 'XXL', 27990, 41, NULL, NULL, NULL, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM products WHERE name = 'Худи Heavy Brown' AND size = 'XXL');

-- ===== Заказы =====
DELETE FROM orders WHERE customer_id IN (SELECT user_id FROM users WHERE username IN ('aruzhan', 'nurlan', 'dana', 'timur', 'madina', 'arman', 'kamila', 'ruslan', 'zhanel', 'sanzhar', 'alina', 'yerbol', 'asel', 'dias', 'inkar'));

INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-05 18:43:58', 'Атырау, ул. Сатпаева 15', '+77015312587', 'PAID', 0.05 FROM users WHERE username = 'aruzhan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 21990 FROM products WHERE name = 'Джинсы Straight Indigo' AND size = '30';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 20990 FROM products WHERE name = 'Джинсы Regular Black' AND size = '36';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '4079', '2026-10-05 20:00:58' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-06 15:26:11', 'Алматы, мкр. Орбита-2, д. 17', '+77776104535', 'CANCELLED', 0.05 FROM users WHERE username = 'nurlan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 7990 FROM products WHERE name = 'Футболка Basic Black' AND size = 'M';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 54990 FROM products WHERE name = 'Тренч City Beige' AND size = 'M';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-12 21:55:09', 'Атырау, ул. Сатпаева 15', '+77479808998', 'PAID', 0.05 FROM users WHERE username = 'dana';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 42990 FROM products WHERE name = 'Бомбер Varsity Navy' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 20990 FROM products WHERE name = 'Свитшот Logo Green' AND size = 'M';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '8594', '2026-10-12 22:55:09' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-15 17:04:35', 'Алматы, ул. Жандосова 58, кв. 12', '+77011013387', 'PAID', 0.05 FROM users WHERE username = 'timur';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 14990 FROM products WHERE name = 'Футболка Polo Navy' AND size = 'M';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 7990 FROM products WHERE name = 'Футболка Basic Black' AND size = 'XL';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CASH', NULL, '2026-10-15 17:24:35' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-16 13:24:58', 'Астана, пр. Кабанбай батыра 11', '+77019141576', 'PAID', 0.05 FROM users WHERE username = 'madina';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 14990 FROM products WHERE name = 'Футболка Polo Navy' AND size = 'L';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '8926', '2026-10-16 13:48:58' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-17 13:58:27', 'Актобе, пр. Абилкайыр хана 62', '+77022263717', 'PAID', 0.05 FROM users WHERE username = 'arman';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 19990 FROM products WHERE name = 'Худи Basic Grey' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 12990 FROM products WHERE name = 'Лонгслив Striped' AND size = 'M';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CASH', NULL, '2026-10-17 15:04:27' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-20 19:08:37', 'Актобе, пр. Абилкайыр хана 62', '+77776276882', 'PAID', 0.05 FROM users WHERE username = 'kamila';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 21990 FROM products WHERE name = 'Джинсы Straight Indigo' AND size = '30';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '2304', '2026-10-20 19:13:37' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-22 13:32:33', 'Актобе, пр. Абилкайыр хана 62', '+77055055929', 'PAID', 0.05 FROM users WHERE username = 'ruslan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 7990 FROM products WHERE name = 'Футболка Basic Black' AND size = 'M';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 18990 FROM products WHERE name = 'Чиносы Beige' AND size = '34';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '6475', '2026-10-22 14:13:33' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-23 12:05:32', 'Астана, пр. Кабанбай батыра 11', '+77054795240', 'PAID', 0.05 FROM users WHERE username = 'zhanel';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 18990 FROM products WHERE name = 'Худи Cropped Lilac' AND size = 'S';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 19990 FROM products WHERE name = 'Худи Basic Grey' AND size = 'L';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '0342', '2026-10-23 13:08:32' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-23 19:08:10', 'Алматы, мкр. Орбита-2, д. 17', '+77026691470', 'PAID', 0.05 FROM users WHERE username = 'sanzhar';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 10990 FROM products WHERE name = 'Футболка Oversize Sand' AND size = 'XL';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CASH', NULL, '2026-10-23 19:42:10' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-25 16:38:46', 'Астана, ул. Сыганак 25, кв. 88', '+77024661376', 'PAID', 0.05 FROM users WHERE username = 'alina';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 27990 FROM products WHERE name = 'Худи Heavy Brown' AND size = 'XXL';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 23990 FROM products WHERE name = 'Карго Utility Khaki' AND size = 'L';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '3083', '2026-10-25 17:39:46' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-26 20:56:00', 'Алматы, ул. Толе би 189, кв. 7', '+77015069158', 'CANCELLED', 0.05 FROM users WHERE username = 'yerbol';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 24990 FROM products WHERE name = 'Джинсы Wide Light Blue' AND size = '30';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-27 11:47:17', 'Атырау, ул. Сатпаева 15', '+77011993541', 'CANCELLED', 0.05 FROM users WHERE username = 'asel';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 74990 FROM products WHERE name = 'Пуховик Winter Pro' AND size = 'L';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-10-28 17:22:48', 'Шымкент, ул. Байтурсынова 20', '+77016477019', 'PAID', 0.05 FROM users WHERE username = 'dias';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 14990 FROM products WHERE name = 'Футболка Polo Navy' AND size = 'XL';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 20990 FROM products WHERE name = 'Джинсы Regular Black' AND size = '34';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '7843', '2026-10-28 17:36:48' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-01 21:51:20', 'Шымкент, ул. Байтурсынова 20', '+77019522721', 'PAID', 0.05 FROM users WHERE username = 'inkar';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 22990 FROM products WHERE name = 'Свитшот Fleece Cream' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 10990 FROM products WHERE name = 'Футболка Oversize Sand' AND size = 'L';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CASH', NULL, '2026-11-01 22:57:20' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-06 18:12:50', 'Алматы, мкр. Орбита-2, д. 17', '+77026691470', 'PAID', 0.05 FROM users WHERE username = 'sanzhar';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 21990 FROM products WHERE name = 'Джинсы Straight Indigo' AND size = '30';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '3740', '2026-11-06 19:07:50' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-07 10:31:16', 'Атырау, ул. Сатпаева 15', '+77479808998', 'PAID', 0.05 FROM users WHERE username = 'dana';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 18990 FROM products WHERE name = 'Чиносы Beige' AND size = '32';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '2982', '2026-11-07 11:22:16' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-07 10:44:33', 'Атырау, ул. Сатпаева 15', '+77479808998', 'PAID', 0.05 FROM users WHERE username = 'dana';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 11990 FROM products WHERE name = 'Футболка Almaty Mountains' AND size = 'S';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 19990 FROM products WHERE name = 'Худи Basic Grey' AND size = 'M';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CASH', NULL, '2026-11-07 11:40:33' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-12 12:04:19', 'Шымкент, ул. Байтурсынова 20', '+77016477019', 'PAID', 0.05 FROM users WHERE username = 'dias';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 14990 FROM products WHERE name = 'Футболка Polo Navy' AND size = 'XL';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '9705', '2026-11-12 12:45:19' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-13 19:25:21', 'Актобе, пр. Абилкайыр хана 62', '+77055055929', 'PAID', 0.05 FROM users WHERE username = 'ruslan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 11990 FROM products WHERE name = 'Футболка Almaty Mountains' AND size = 'M';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 74990 FROM products WHERE name = 'Пуховик Winter Pro' AND size = 'M';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '3309', '2026-11-13 19:48:21' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-15 19:14:36', 'Астана, пр. Кабанбай батыра 11', '+77019141576', 'PAID', 0.05 FROM users WHERE username = 'madina';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 20990 FROM products WHERE name = 'Свитшот Logo Green' AND size = 'M';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 18990 FROM products WHERE name = 'Чиносы Beige' AND size = '34';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '1342', '2026-11-15 19:36:36' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-17 20:05:57', 'Астана, пр. Кабанбай батыра 11', '+77019141576', 'PAID', 0.05 FROM users WHERE username = 'madina';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 20990 FROM products WHERE name = 'Свитшот Logo Green' AND size = 'M';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 42990 FROM products WHERE name = 'Бомбер Varsity Navy' AND size = 'L';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '3832', '2026-11-17 21:13:57' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-18 15:13:31', 'Актобе, пр. Абилкайыр хана 62', '+77022263717', 'PAID', 0.05 FROM users WHERE username = 'arman';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 42990 FROM products WHERE name = 'Бомбер Varsity Navy' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 10990 FROM products WHERE name = 'Футболка Oversize Sand' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 7990 FROM products WHERE name = 'Футболка Basic White' AND size = 'S';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '5547', '2026-11-18 15:38:31' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-18 19:45:58', 'Алматы, ул. Жандосова 58, кв. 12', '+77011013387', 'CANCELLED', 0.05 FROM users WHERE username = 'timur';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 24990 FROM products WHERE name = 'Худи Zip Black' AND size = 'XL';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-18 17:44:26', 'Алматы, мкр. Орбита-2, д. 17', '+77776104535', 'PAID', 0.05 FROM users WHERE username = 'nurlan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 20990 FROM products WHERE name = 'Джинсы Regular Black' AND size = '34';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 23990 FROM products WHERE name = 'Карго Utility Khaki' AND size = 'L';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '3435', '2026-11-18 18:18:26' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-20 17:22:12', 'Алматы, мкр. Орбита-2, д. 17', '+77776104535', 'PAID', 0.05 FROM users WHERE username = 'nurlan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 11990 FROM products WHERE name = 'Футболка Almaty Mountains' AND size = 'S';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 18990 FROM products WHERE name = 'Чиносы Beige' AND size = '32';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 18990 FROM products WHERE name = 'Худи Cropped Lilac' AND size = 'XS';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '1500', '2026-11-20 18:00:12' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-21 11:58:07', 'Алматы, мкр. Орбита-2, д. 17', '+77776104535', 'CANCELLED', 0.05 FROM users WHERE username = 'nurlan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 19990 FROM products WHERE name = 'Худи Basic Grey' AND size = 'M';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-23 21:18:24', 'Алматы, мкр. Орбита-2, д. 17', '+77776104535', 'PAID', 0.05 FROM users WHERE username = 'nurlan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 54990 FROM products WHERE name = 'Тренч City Beige' AND size = 'S';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '6049', '2026-11-23 21:57:24' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-26 21:56:34', 'Атырау, ул. Сатпаева 15', '+77479808998', 'CANCELLED', 0.05 FROM users WHERE username = 'dana';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 7990 FROM products WHERE name = 'Футболка Basic White' AND size = 'XL';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 23990 FROM products WHERE name = 'Карго Utility Khaki' AND size = 'L';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-28 11:38:44', 'Атырау, ул. Сатпаева 15', '+77011993541', 'PAID', 0.05 FROM users WHERE username = 'asel';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 12990 FROM products WHERE name = 'Лонгслив Striped' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 21990 FROM products WHERE name = 'Джинсы Straight Indigo' AND size = '30';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '3318', '2026-11-28 13:00:44' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-29 19:35:08', 'Шымкент, ул. Байтурсынова 20', '+77016477019', 'PAID', 0.05 FROM users WHERE username = 'dias';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 7990 FROM products WHERE name = 'Футболка Basic Black' AND size = 'M';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 24990 FROM products WHERE name = 'Худи Zip Black' AND size = 'XL';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 22990 FROM products WHERE name = 'Свитшот Fleece Cream' AND size = 'L';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '1944', '2026-11-29 20:13:08' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-29 19:25:11', 'Алматы, ул. Жандосова 58, кв. 12', '+77011013387', 'PAID', 0.05 FROM users WHERE username = 'timur';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 12990 FROM products WHERE name = 'Лонгслив Striped' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 23990 FROM products WHERE name = 'Карго Utility Khaki' AND size = 'M';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '6518', '2026-11-29 19:45:11' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-11-30 17:03:23', 'Алматы, мкр. Орбита-2, д. 17', '+77776104535', 'PAID', 0.05 FROM users WHERE username = 'nurlan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 23990 FROM products WHERE name = 'Карго Utility Khaki' AND size = 'L';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '4325', '2026-11-30 17:26:23' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-02 13:43:56', 'Атырау, ул. Сатпаева 15', '+77015312587', 'PAID', 0.05 FROM users WHERE username = 'aruzhan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 23990 FROM products WHERE name = 'Карго Utility Khaki' AND size = 'M';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '5525', '2026-12-02 14:21:56' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-02 10:57:28', 'Актобе, пр. Абилкайыр хана 62', '+77022263717', 'PAID', 0.05 FROM users WHERE username = 'arman';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 29990 FROM products WHERE name = 'Жилет Puffer Black' AND size = 'XL';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 11990 FROM products WHERE name = 'Футболка Almaty Mountains' AND size = 'S';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '4167', '2026-12-02 11:18:28' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-04 20:15:53', 'Алматы, ул. Толе би 189, кв. 7', '+77015069158', 'PAID', 0.05 FROM users WHERE username = 'yerbol';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 7990 FROM products WHERE name = 'Футболка Basic Black' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 59990 FROM products WHERE name = 'Парка Urban Olive' AND size = 'L';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '0030', '2026-12-04 20:45:53' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-04 16:30:37', 'Астана, пр. Кабанбай батыра 11', '+77054795240', 'PAID', 0.05 FROM users WHERE username = 'zhanel';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 10990 FROM products WHERE name = 'Футболка Oversize Sand' AND size = 'XL';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 74990 FROM products WHERE name = 'Пуховик Winter Pro' AND size = 'XL';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '4827', '2026-12-04 17:21:37' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-05 10:10:59', 'Актобе, пр. Абилкайыр хана 62', '+77055055929', 'PAID', 0.05 FROM users WHERE username = 'ruslan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 24990 FROM products WHERE name = 'Джинсы Wide Light Blue' AND size = '28';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 29990 FROM products WHERE name = 'Жилет Puffer Black' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 18990 FROM products WHERE name = 'Худи Cropped Lilac' AND size = 'M';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CASH', NULL, '2026-12-05 11:00:59' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-07 16:56:00', 'Алматы, мкр. Орбита-2, д. 17', '+77026691470', 'PAID', 0.05 FROM users WHERE username = 'sanzhar';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 14990 FROM products WHERE name = 'Футболка Polo Navy' AND size = 'XL';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 20990 FROM products WHERE name = 'Джинсы Regular Black' AND size = '36';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CASH', NULL, '2026-12-07 17:46:00' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-08 21:03:41', 'Алматы, ул. Жандосова 58, кв. 12', '+77011013387', 'NEW', 0.05 FROM users WHERE username = 'timur';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 13490 FROM products WHERE name = 'Лонгслив Rib Grey' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 7990 FROM products WHERE name = 'Футболка Basic White' AND size = 'L';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-11 11:22:58', 'Атырау, ул. Сатпаева 15', '+77011993541', 'PAID', 0.05 FROM users WHERE username = 'asel';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 18990 FROM products WHERE name = 'Чиносы Beige' AND size = '32';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 24990 FROM products WHERE name = 'Худи Zip Black' AND size = 'XL';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 19990 FROM products WHERE name = 'Худи Basic Grey' AND size = 'S';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '5876', '2026-12-11 11:58:58' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-12 10:23:07', 'Актобе, пр. Абилкайыр хана 62', '+77776276882', 'NEW', 0.05 FROM users WHERE username = 'kamila';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 11990 FROM products WHERE name = 'Футболка Almaty Mountains' AND size = 'L';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-15 18:39:27', 'Алматы, мкр. Орбита-2, д. 17', '+77776104535', 'PAID', 0.05 FROM users WHERE username = 'nurlan';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 42990 FROM products WHERE name = 'Бомбер Varsity Navy' AND size = 'M';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 18990 FROM products WHERE name = 'Худи Cropped Lilac' AND size = 'M';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CASH', NULL, '2026-12-15 19:41:27' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-15 19:38:55', 'Атырау, ул. Сатпаева 15', '+77479808998', 'CANCELLED', 0.05 FROM users WHERE username = 'dana';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 22990 FROM products WHERE name = 'Свитшот Fleece Cream' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 2, 7990 FROM products WHERE name = 'Футболка Basic White' AND size = 'L';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 10990 FROM products WHERE name = 'Футболка Oversize Sand' AND size = 'XL';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-17 18:30:43', 'Шымкент, ул. Байтурсынова 20', '+77016477019', 'PAID', 0.05 FROM users WHERE username = 'dias';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 74990 FROM products WHERE name = 'Пуховик Winter Pro' AND size = 'M';
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 7990 FROM products WHERE name = 'Футболка Basic Black' AND size = 'M';
INSERT INTO payments (order_id, amount, method, card_last4, paid_at) SELECT @o, ROUND(SUM(quantity * price) * 0.95, 2), 'CARD', '3973', '2026-12-17 19:21:43' FROM order_items WHERE order_id = @o;
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-18 12:11:49', 'Шымкент, ул. Байтурсынова 20', '+77016477019', 'NEW', 0.05 FROM users WHERE username = 'dias';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 20990 FROM products WHERE name = 'Джинсы Regular Black' AND size = '32';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-19 17:13:58', 'Актобе, пр. Абилкайыр хана 62', '+77022263717', 'NEW', 0.05 FROM users WHERE username = 'arman';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 20990 FROM products WHERE name = 'Джинсы Regular Black' AND size = '34';
INSERT INTO orders (customer_id, created_at, address, phone, status, discount_rate)
SELECT user_id, '2026-12-20 10:30:44', 'Актобе, пр. Абилкайыр хана 62', '+77022263717', 'NEW', 0.05 FROM users WHERE username = 'arman';
SET @o = LAST_INSERT_ID();
INSERT INTO order_items (order_id, product_id, quantity, price) SELECT @o, MIN(product_id), 1, 19990 FROM products WHERE name = 'Худи Basic Grey' AND size = 'L';

-- Проверка: сколько записей получилось
SELECT (SELECT COUNT(*) FROM users) AS users, (SELECT COUNT(*) FROM products) AS products, (SELECT COUNT(*) FROM orders) AS orders, (SELECT COUNT(*) FROM order_items) AS items, (SELECT COUNT(*) FROM payments) AS payments;
