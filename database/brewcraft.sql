CREATE DATABASE IF NOT EXISTS brewcraft;
USE brewcraft;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Categories Table
CREATE TABLE IF NOT EXISTS categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255) NULL
);

-- 3. Inventory Table
CREATE TABLE IF NOT EXISTS inventory (
    inventory_id INT AUTO_INCREMENT PRIMARY KEY,
    ingredient_name VARCHAR(100) UNIQUE NOT NULL,
    stock_quantity DECIMAL(10,2) NOT NULL CHECK (stock_quantity >= 0),
    unit_of_measure VARCHAR(20) NOT NULL,
    reorder_level DECIMAL(10,2) NOT NULL
);

-- 4. Menu Items Table
CREATE TABLE IF NOT EXISTS menu_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    ingredient_id INT NULL,
    item_name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL CHECK (price > 0),
    is_available BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (category_id) REFERENCES categories(category_id) ON DELETE CASCADE,
    FOREIGN KEY (ingredient_id) REFERENCES inventory(inventory_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS menu_item_ingredients (
    recipe_id INT AUTO_INCREMENT PRIMARY KEY,
    item_id INT NOT NULL,
    inventory_id INT NOT NULL,
    quantity_required DECIMAL(10,2) NOT NULL CHECK (quantity_required > 0),
    UNIQUE KEY uq_menu_ingredient (item_id, inventory_id),
    FOREIGN KEY (item_id) REFERENCES menu_items(item_id) ON DELETE CASCADE,
    FOREIGN KEY (inventory_id) REFERENCES inventory(inventory_id) ON DELETE RESTRICT
);

-- 5. Orders Table
CREATE TABLE IF NOT EXISTS orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NULL,
    order_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10,2) NOT NULL CHECK (total_amount >= 0),
    order_status VARCHAR(20) DEFAULT 'Pending',
    FOREIGN KEY (customer_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 6. Order Items Table
CREATE TABLE IF NOT EXISTS order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES menu_items(item_id)
);

-- 7. Invoices Table
CREATE TABLE IF NOT EXISTS invoices (
    invoice_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL UNIQUE,
    payment_mode VARCHAR(20) NOT NULL,
    amount_paid DECIMAL(10,2) NOT NULL,
    issued_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
);

-- Sample demo users
INSERT INTO users (username, password_hash, role, full_name) VALUES
('admin1', SHA2('admin123', 256), 'ADMIN', 'Admin User'),
('staff1', SHA2('staff123', 256), 'CASHIER', 'Demo Cashier');

-- Sample demo Categories
INSERT INTO categories (category_id, category_name, description) VALUES
(1, 'Coffee & Beverages', NULL),
(2, 'Snacks & Bakery', NULL);

-- Sample demo Inventory
INSERT INTO inventory (inventory_id, ingredient_name, stock_quantity, unit_of_measure, reorder_level) VALUES
(1, 'Espresso Roast Beans', 4874.00, 'g', 1000.00),
(2, 'Whole Milk', 24240.00, 'ml', 5000.00),
(3, 'Dark Chocolate Syrup', 2500.00, 'ml', 500.00),
(4, 'Matcha Powder', 1488.00, 'g', 300.00),
(5, 'Butter Croissants', 12.00, 'pcs', 10.00),
(6, 'Artisan Sourdough Bread', 22.00, 'slices', 8.00),
(7, 'Cheddar Cheese Slices', 42.00, 'pcs', 12.00);

-- Sample demo Menu Items
INSERT INTO menu_items (item_id, category_id, ingredient_id, item_name, price, is_available) VALUES
(1, 1, NULL, 'Classic Espresso', 100.00, 1),
(2, 1, NULL, 'Cafe Latte', 120.00, 1),
(3, 1, NULL, 'Mocha Espresso', 150.00, 1),
(4, 1, NULL, 'Iced Matcha Latte', 180.00, 1),
(5, 2, NULL, 'Butter Croissant', 100.00, 1),
(6, 2, NULL, 'Grilled Cheese Toastie', 120.00, 1);

-- Sample demo Menu Item Ingredients (Recipes)
INSERT INTO menu_item_ingredients (recipe_id, item_id, inventory_id, quantity_required) VALUES
(1, 1, 1, 18.00),
(2, 2, 1, 18.00),
(3, 2, 2, 180.00),
(4, 3, 1, 18.00),
(5, 3, 2, 160.00),
(6, 3, 3, 25.00),
(7, 4, 4, 6.00),
(8, 4, 2, 200.00),
(9, 5, 5, 1.00),
(10, 6, 6, 2.00),
(11, 6, 7, 2.00);