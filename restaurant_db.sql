-- 1. Create the Database
CREATE DATABASE IF NOT EXISTS restaurant_db;
USE restaurant_db;

-- 2. Create Customer Table
CREATE TABLE IF NOT EXISTS customer (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL
);

-- 3. Create Menu Item Table
CREATE TABLE IF NOT EXISTS menu_item (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    item_type ENUM('FOOD', 'DRINK', 'DESSERT') NOT NULL
);

-- 4. Create Restaurant Order Table
CREATE TABLE IF NOT EXISTS restaurant_order (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id) ON DELETE CASCADE
);

-- 5. Create Order Item Link Table
CREATE TABLE IF NOT EXISTS order_item (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES restaurant_order(order_id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES menu_item(item_id) ON DELETE CASCADE
);

use restaurant_db;
SELECT * FROM customer

use restaurant_db;
SELECT * FROM menu_item