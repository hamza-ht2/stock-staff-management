-- Create schema for avafx application
CREATE DATABASE IF NOT EXISTS stockdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE stockdb;

CREATE TABLE IF NOT EXISTS users (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS employees (
                                         id INT AUTO_INCREMENT PRIMARY KEY,
                                         name VARCHAR(200) NOT NULL,
    email VARCHAR(200),
    position VARCHAR(100),
    user_id INT DEFAULT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS categories (
                                          id INT AUTO_INCREMENT PRIMARY KEY,
                                          name VARCHAR(200) NOT NULL,
    parent VARCHAR(200)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS products (
                                        id INT AUTO_INCREMENT PRIMARY KEY,
                                        name VARCHAR(255) NOT NULL,
    category_id INT DEFAULT NULL,
    subcategory VARCHAR(255),
    price DECIMAL(12,2) DEFAULT 0.00,
    discount DOUBLE DEFAULT 0.0,
    stock INT DEFAULT 0,
    image_path VARCHAR(512),
    created_by INT DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NULL,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS activity_logs (
                                             id INT AUTO_INCREMENT PRIMARY KEY,
                                             user_id INT,
                                             action VARCHAR(50),
    target_type VARCHAR(50),
    target_id INT,
    details TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
    ) ENGINE=InnoDB;

CREATE TABLE notifications (
                               id INT PRIMARY KEY AUTO_INCREMENT,
                               recipient_id INT,           -- Link to Employee/User ID
                               message VARCHAR(255),
                               type VARCHAR(50),           -- e.g., 'LOW_STOCK', 'ADMIN_MESSAGE'
                               is_read BOOLEAN DEFAULT FALSE,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (recipient_id) REFERENCES users(id)
);
SELECT id, username FROM users;

-- 2. See who is in your employees table
SELECT id, name, user_id FROM employees;

-- 3. Link them! (Example: This gives Employee #1 the User account #2)
-- REPLACE the numbers based on what you saw in the SELECT commands above.
UPDATE employees SET user_id = 2 WHERE id = 1;

UPDATE notifications SET recipient_id = 1 WHERE recipient_id = 9;