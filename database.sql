-- ==============================================================================
-- DINEEASE – RESTAURANT MANAGEMENT SYSTEM
-- Database Schema & Sample Starter Data
-- Target Database: MySQL 8.0+
-- ==============================================================================

CREATE DATABASE IF NOT EXISTS restaurant_db;
USE restaurant_db;

-- Disable foreign key checks during setup
SET FOREIGN_KEY_CHECKS = 0;

-- Drop existing tables to allow clean re-import
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS bills;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS menu_items;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS restaurant_tables;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------------------------
-- 1. Table: restaurant_tables
-- Stores physical and virtual table allocations and statuses
-- ------------------------------------------------------------------------------
CREATE TABLE restaurant_tables (
    table_id INT AUTO_INCREMENT PRIMARY KEY,
    table_number VARCHAR(20) NOT NULL UNIQUE,
    seating_capacity INT NOT NULL,
    status ENUM('AVAILABLE', 'OCCUPIED') DEFAULT 'AVAILABLE',
    location VARCHAR(50) DEFAULT 'Main Dining',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------------------------
-- 2. Table: customers
-- Stores customer profiles for table allocation and billing records
-- ------------------------------------------------------------------------------
CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------------------------
-- 3. Table: menu_items
-- Stores food items, categories, prices, and availability
-- ------------------------------------------------------------------------------
CREATE TABLE menu_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    category VARCHAR(50) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255),
    is_available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------------------------
-- 4. Table: orders
-- Stores customer orders assigned to tables
-- ------------------------------------------------------------------------------
CREATE TABLE orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    table_id INT NOT NULL,
    customer_id INT,
    order_status ENUM('PENDING', 'PREPARING', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING',
    total_amount DECIMAL(10, 2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_table FOREIGN KEY (table_id) 
        REFERENCES restaurant_tables(table_id) ON UPDATE CASCADE,
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) 
        REFERENCES customers(customer_id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------------------------
-- 5. Table: order_items
-- Stores individual food items belonging to an order
-- ------------------------------------------------------------------------------
CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) 
        REFERENCES orders(order_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_order_items_item FOREIGN KEY (item_id) 
        REFERENCES menu_items(item_id) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------------------------
-- 6. Table: bills
-- Stores detailed billing calculations, taxes, discounts, and payable amounts
-- ------------------------------------------------------------------------------
CREATE TABLE bills (
    bill_id INT AUTO_INCREMENT PRIMARY KEY,
    bill_number VARCHAR(50) NOT NULL UNIQUE,
    order_id INT NOT NULL UNIQUE,
    subtotal DECIMAL(10, 2) NOT NULL,
    tax_percentage DECIMAL(5, 2) DEFAULT 5.00,
    tax_amount DECIMAL(10, 2) NOT NULL,
    discount_type VARCHAR(20) DEFAULT 'NONE',
    discount_amount DECIMAL(10, 2) DEFAULT 0.00,
    final_amount DECIMAL(10, 2) NOT NULL,
    bill_status ENUM('PENDING', 'PAID', 'CANCELLED') DEFAULT 'PENDING',
    bill_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bills_order FOREIGN KEY (order_id) 
        REFERENCES orders(order_id) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------------------------
-- 7. Table: payments
-- Stores payment records linked to bills with transactional integrity
-- ------------------------------------------------------------------------------
CREATE TABLE payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL,
    payment_method ENUM('CASH', 'UPI', 'CARD') NOT NULL,
    amount_paid DECIMAL(10, 2) NOT NULL,
    payment_status ENUM('PENDING', 'PAID') DEFAULT 'PAID',
    transaction_reference VARCHAR(100),
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payments_bill FOREIGN KEY (bill_id) 
        REFERENCES bills(bill_id) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------------------------
-- 8. Table: users
-- Stores staff login credentials and roles for DineEase access
-- ------------------------------------------------------------------------------
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role ENUM('MANAGER', 'CASHIER', 'STAFF') DEFAULT 'STAFF',
    phone VARCHAR(20),
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ==============================================================================
-- STARTER SAMPLE DATA FOR TESTING & VIVA DEMONSTRATION
-- ==============================================================================

-- 1. Insert Initial Tables
INSERT INTO restaurant_tables (table_number, seating_capacity, status, location) VALUES
('Table 1', 2, 'AVAILABLE', 'Window Area'),
('Table 2', 4, 'AVAILABLE', 'Main Dining'),
('Table 3', 4, 'AVAILABLE', 'Main Dining'),
('Table 4', 6, 'AVAILABLE', 'Family Section'),
('Table 5', 8, 'AVAILABLE', 'Family Section'),
('Table 6', 2, 'AVAILABLE', 'Terrace / Balcony'),
('Table 7', 4, 'AVAILABLE', 'Terrace / Balcony'),
('Table 8', 6, 'AVAILABLE', 'VIP Lounge');

-- 2. Insert Menu Items across diverse categories
INSERT INTO menu_items (name, category, price, description, is_available) VALUES
-- Appetizers / Starters
('Paneer Tikka', 'Starters', 240.00, 'Marinated cottage cheese grilled in tandoor with spices', TRUE),
('Crispy Corn', 'Starters', 180.00, 'Fried sweet corn tossed with pepper and herbs', TRUE),
('Veg Spring Rolls', 'Starters', 160.00, 'Crispy rolls filled with shredded seasonal vegetables', TRUE),
('Chicken Tikka', 'Starters', 290.00, 'Boneless tender chicken pieces marinated in yogurt & red chili', TRUE),
('Fish Fingers', 'Starters', 320.00, 'Crispy batter-fried fish served with tartar dip', TRUE),

-- Main Course
('Paneer Butter Masala', 'Main Course', 280.00, 'Rich, creamy tomato gravy with cottage cheese cubes', TRUE),
('Dal Makhani', 'Main Course', 220.00, 'Slow cooked black lentils with cream and butter', TRUE),
('Kadai Veg', 'Main Course', 230.00, 'Mixed vegetables cooked with capsicum and freshly ground spices', TRUE),
('Butter Chicken', 'Main Course', 340.00, 'Classic Punjabi chicken curry in velvety butter gravy', TRUE),
('Mutton Rogan Josh', 'Main Course', 420.00, 'Aromatic Kashmiri mutton stew with fennel and ginger', TRUE),

-- Breads & Rice
('Butter Naan', 'Breads & Rice', 50.00, 'Traditional clay oven baked leavened bread brushed with butter', TRUE),
('Garlic Naan', 'Breads & Rice', 65.00, 'Fluffy naan flavored with minced garlic and coriander', TRUE),
('Tandoori Roti', 'Breads & Rice', 30.00, 'Whole wheat flatbread prepared in clay tandoor', TRUE),
('Veg Dum Biryani', 'Breads & Rice', 240.00, 'Fragrant basmati rice layered with spiced vegetables and saffron', TRUE),
('Chicken Dum Biryani', 'Breads & Rice', 310.00, 'Layered basmati rice with succulent chicken & aromatic whole spices', TRUE),
('Jeera Rice', 'Breads & Rice', 150.00, 'Basmati rice tempered with roasted cumin seeds & ghee', TRUE),

-- Beverages
('Fresh Lime Soda', 'Beverages', 70.00, 'Refreshing lime juice served sweet, salted or mixed', TRUE),
('Masala Lemonade', 'Beverages', 80.00, 'Traditional spiced Indian summer cooler', TRUE),
('Cold Coffee with Ice Cream', 'Beverages', 130.00, 'Rich blended coffee topped with vanilla ice cream', TRUE),
('Mango Lassi', 'Beverages', 110.00, 'Thick yogurt shake blended with fresh mango pulp', TRUE),
('Mineral Water', 'Beverages', 30.00, '1 Litre packaged drinking water', TRUE),

-- Desserts
('Gulab Jamun (2 Pcs)', 'Desserts', 90.00, 'Warm milk solids dumplings soaked in rose flavored sugar syrup', TRUE),
('Sizzling Brownie with Ice Cream', 'Desserts', 180.00, 'Hot chocolate walnut brownie on sizzling iron skillet', TRUE),
('Rasmalai (2 Pcs)', 'Desserts', 120.00, 'Soft spongy cottage cheese patties steeped in cardamom milk', TRUE),
('Vanilla Bean Ice Cream', 'Desserts', 80.00, 'Classic double scoop creamy vanilla ice cream', TRUE);

-- 3. Insert Starter Customers
INSERT INTO customers (name, phone, email) VALUES
('Rahul Sharma', '9876543210', 'rahul.sharma@example.com'),
('Priya Patel', '9123456780', 'priya.patel@example.com'),
('Amit Verma', '9811223344', 'amit.verma@example.com');

-- 4. Insert Sample Historical Completed Order for Demonstration / Dashboard Stats
INSERT INTO orders (order_id, table_id, customer_id, order_status, total_amount, created_at)
VALUES (101, 1, 1, 'COMPLETED', 690.00, NOW() - INTERVAL 2 HOUR);

INSERT INTO order_items (order_id, item_id, quantity, unit_price, subtotal) VALUES
(101, 1, 1, 240.00, 240.00), -- Paneer Tikka
(101, 6, 1, 280.00, 280.00), -- Paneer Butter Masala
(101, 11, 2, 50.00, 100.00), -- 2 Butter Naan
(101, 17, 1, 70.00, 70.00);  -- Fresh Lime Soda (Total: 240+280+100+70 = 690.00)

-- 5. Insert Sample Bill
-- Subtotal: 690.00, Tax 5% = 34.50, Flat Discount: 50.00, Final: 674.50
INSERT INTO bills (bill_id, bill_number, order_id, subtotal, tax_percentage, tax_amount, discount_type, discount_amount, final_amount, bill_status, bill_date)
VALUES (1, 'BILL-2026-1001', 101, 690.00, 5.00, 34.50, 'FLAT', 50.00, 674.50, 'PAID', NOW() - INTERVAL 1 HOUR);

-- 6. Insert Sample Payment
INSERT INTO payments (payment_id, bill_id, payment_method, amount_paid, payment_status, transaction_reference, payment_date)
VALUES (1, 1, 'UPI', 674.50, 'PAID', 'UPI-REF-88492019', NOW() - INTERVAL 50 MINUTE);

-- 7. Insert Default Staff Login Accounts
INSERT INTO users (username, password, full_name, role, phone, email) VALUES
('admin', 'admin123', 'Restaurant Manager', 'MANAGER', '9876543210', 'admin@dineease.com'),
('cashier', 'cashier123', 'Front Desk Cashier', 'CASHIER', '9876543211', 'cashier@dineease.com'),
('staff', 'staff123', 'Dining Floor Staff', 'STAFF', '9876543212', 'staff@dineease.com');
