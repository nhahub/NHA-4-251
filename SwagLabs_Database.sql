IF DB_ID('SwagLabsDB') IS NOT NULL
BEGIN
    ALTER DATABASE SwagLabsDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE SwagLabsDB;
END
GO

CREATE DATABASE SwagLabsDB;
GO
USE SwagLabsDB;
GO

CREATE TABLE Categories (
    category_id INT IDENTITY(1,1) PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE Users (
    user_id INT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    zip_code VARCHAR(10) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT GETDATE()
);

CREATE TABLE Products (
    product_id INT IDENTITY(1,1) PRIMARY KEY,
    category_id INT NOT NULL FOREIGN KEY REFERENCES Categories(category_id),
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    stock_quantity INT NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    image_url VARCHAR(200)
);

CREATE TABLE CartItems (
    cart_item_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL FOREIGN KEY REFERENCES Users(user_id) ON DELETE CASCADE,
    product_id INT NOT NULL FOREIGN KEY REFERENCES Products(product_id) ON DELETE CASCADE,
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0),
    CONSTRAINT uq_cart_user_product UNIQUE (user_id, product_id)
);

CREATE TABLE Orders (
    order_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL FOREIGN KEY REFERENCES Users(user_id),
    order_date DATETIME NOT NULL DEFAULT GETDATE(),
    total_amount DECIMAL(10,2) NOT NULL CHECK (total_amount >= 0)
);

CREATE TABLE OrderItems (
    order_item_id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL FOREIGN KEY REFERENCES Orders(order_id) ON DELETE CASCADE,
    product_id INT NOT NULL FOREIGN KEY REFERENCES Products(product_id),
    quantity INT NOT NULL CHECK (quantity >= 0),
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0)
);

CREATE INDEX idx_products_category ON Products(category_id);
CREATE INDEX idx_orders_user ON Orders(user_id);
CREATE INDEX idx_orderitems_order ON OrderItems(order_id);

GO

CREATE VIEW vw_UserOrderHistory AS
SELECT u.user_id, u.username, o.order_id, o.order_date, o.total_amount
FROM Users u
JOIN Orders o ON u.user_id = o.user_id;
GO

CREATE VIEW vw_LowStockProducts AS
SELECT product_id, name, stock_quantity
FROM Products
WHERE stock_quantity < 5;
GO

INSERT INTO Categories (category_name) VALUES
('Apparel'), ('Accessories'), ('Kids');

INSERT INTO Users (username, password_hash, first_name, last_name, zip_code) VALUES
('standard_user', CONVERT(CHAR(64), HASHBYTES('SHA2_256', 'secret_sauce'), 2), 'Ahmed', 'Salah', '11511'),
('locked_out_user', CONVERT(CHAR(64), HASHBYTES('SHA2_256', 'secret_sauce'), 2), 'Mona', 'Ibrahim', '21500'),
('problem_user', CONVERT(CHAR(64), HASHBYTES('SHA2_256', 'secret_sauce'), 2), 'Karim', 'Fathy', '35100'),
('performance_glitch_user', CONVERT(CHAR(64), HASHBYTES('SHA2_256', 'secret_sauce'), 2), 'Nour', 'Hassan', '41522'),
('error_user', CONVERT(CHAR(64), HASHBYTES('SHA2_256', 'secret_sauce'), 2), 'Sara', 'Youssef', '12611'),
('visual_user', CONVERT(CHAR(64), HASHBYTES('SHA2_256', 'secret_sauce'), 2), 'Omar', 'Adel', '31527');

INSERT INTO Products (category_id, name, description, price, stock_quantity, image_url) VALUES
(2, 'Sauce Labs Backpack', 'carry.allTheThings() with the sleek, streamlined Sly Pack', 29.99, 12, 'sauce-backpack-1200x1500.jpg'),
(2, 'Sauce Labs Bike Light', 'A red light isn''t the desired state in testing', 9.99, 20, 'bike-light-1200x1500.jpg'),
(1, 'Sauce Labs Bolt T-Shirt', 'Get your testing superhero on', 15.99, 15, 'bolt-shirt-1200x1500.jpg'),
(1, 'Sauce Labs Fleece Jacket', 'It''s not every day that you come across a midweight quarter-zip fleece', 49.99, 3, 'sauce-pullover-1200x1500.jpg'),
(3, 'Sauce Labs Onesie', 'Rib snap infant onesie for the junior automation engineer', 7.99, 8, 'red-onesie-1200x1500.jpg'),
(1, 'Test.allTheThings() T-Shirt (Red)', 'This classic Sauce Labs t-shirt is perfect', 15.99, 10, 'red-tatt-1200x1500.jpg');

INSERT INTO Orders (user_id, order_date, total_amount) VALUES
(1, '2026-06-01 10:15:00', 0.00),
(2, '2026-06-02 14:30:00', 0.00);

INSERT INTO OrderItems (order_id, product_id, quantity, price) VALUES
(1, 1, 0, 0.00),
(2, 1, 0, 0.00);
