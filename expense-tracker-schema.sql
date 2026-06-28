-- ====================================================
-- EXPENSE TRACKER DATABASE SCHEMA
-- MySQL 8.0+
-- ====================================================

-- Create Database
CREATE DATABASE IF NOT EXISTS expense_tracker_db;
USE expense_tracker_db;

-- ====================================================
-- USERS TABLE
-- ====================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- User Info
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    
    -- Contact Info
    phone_number VARCHAR(20),
    address VARCHAR(255),
    
    -- Status
    is_active BOOLEAN DEFAULT TRUE,
    
    -- Timestamps
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    
    -- Indexes
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ====================================================
-- EXPENSES TABLE
-- ====================================================
CREATE TABLE IF NOT EXISTS expenses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- Foreign Key
    user_id BIGINT NOT NULL,
    
    -- Expense Details
    description VARCHAR(255) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    category VARCHAR(50) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    expense_date DATE NOT NULL,
    
    -- Additional Info
    notes TEXT,
    receipt_url VARCHAR(500),
    
    -- Recurring
    is_recurring BOOLEAN DEFAULT FALSE,
    recurring_type VARCHAR(20),
    
    -- Timestamps
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign Key Constraint
    CONSTRAINT fk_expenses_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Indexes
    INDEX idx_user_id (user_id),
    INDEX idx_expense_date (expense_date),
    INDEX idx_category (category),
    INDEX idx_payment_method (payment_method),
    INDEX idx_created_at (created_at),
    INDEX idx_user_date (user_id, expense_date),
    INDEX idx_user_category_date (user_id, category, expense_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ====================================================
-- OTP VERIFICATION TABLE
-- ====================================================
CREATE TABLE IF NOT EXISTS otp_verifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- User Email
    email VARCHAR(100) NOT NULL,
    
    -- OTP Details
    otp_code VARCHAR(6) NOT NULL,
    otp_type ENUM('PASSWORD_RESET', 'EMAIL_VERIFICATION') NOT NULL DEFAULT 'PASSWORD_RESET',
    
    -- Status
    is_verified BOOLEAN DEFAULT FALSE,
    
    -- Timestamps
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    verified_at TIMESTAMP NULL,
    
    -- Indexes
    INDEX idx_email (email),
    INDEX idx_email_type (email, otp_type),
    INDEX idx_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ====================================================
-- PASSWORD RESET TOKENS TABLE (Optional, for additional security)
-- ====================================================
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- User Email
    email VARCHAR(100) NOT NULL,
    
    -- Token
    token VARCHAR(255) NOT NULL UNIQUE,
    
    -- Status
    is_used BOOLEAN DEFAULT FALSE,
    
    -- Timestamps
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    
    -- Indexes
    INDEX idx_email (email),
    INDEX idx_token (token),
    INDEX idx_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ====================================================
-- CATEGORIES TABLE (Optional, for custom categories)
-- ====================================================
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- User Reference (NULL for default categories)
    user_id BIGINT,
    
    -- Category Info
    name VARCHAR(50) NOT NULL,
    color_code VARCHAR(7),
    icon_url VARCHAR(500),
    
    -- Type
    is_default BOOLEAN DEFAULT FALSE,
    
    -- Timestamps
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign Key
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Unique Constraint
    UNIQUE KEY unique_user_category (user_id, name),
    
    -- Indexes
    INDEX idx_user_id (user_id),
    INDEX idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ====================================================
-- AUDIT LOG TABLE (Optional, for tracking changes)
-- ====================================================
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    
    -- User Reference
    user_id BIGINT,
    
    -- Action Details
    action VARCHAR(50) NOT NULL,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    old_value JSON,
    new_value JSON,
    
    -- Metadata
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    
    -- Timestamp
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign Key
    CONSTRAINT fk_audit_logs_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    
    -- Indexes
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at),
    INDEX idx_action (action)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ====================================================
-- INSERT DEFAULT CATEGORIES
-- ====================================================
INSERT INTO categories (name, is_default) VALUES
('Food & Groceries', TRUE),
('Transport', TRUE),
('Utilities', TRUE),
('Entertainment', TRUE),
('Shopping', TRUE),
('Health & Medical', TRUE),
('Education', TRUE),
('Other', TRUE);

-- ====================================================
-- CREATE VIEWS FOR REPORTING
-- ====================================================

-- Monthly Expense Summary
CREATE VIEW IF NOT EXISTS monthly_expense_summary AS
SELECT 
    e.user_id,
    YEAR(e.expense_date) AS year,
    MONTH(e.expense_date) AS month,
    DATE_FORMAT(e.expense_date, '%Y-%m') AS month_date,
    e.category,
    COUNT(*) AS transaction_count,
    SUM(e.amount) AS total_amount,
    AVG(e.amount) AS average_amount,
    MAX(e.amount) AS max_amount,
    MIN(e.amount) AS min_amount
FROM expenses e
GROUP BY e.user_id, YEAR(e.expense_date), MONTH(e.expense_date), e.category;

-- Category Expense Summary
CREATE VIEW IF NOT EXISTS category_expense_summary AS
SELECT 
    e.user_id,
    e.category,
    COUNT(*) AS transaction_count,
    SUM(e.amount) AS total_amount,
    AVG(e.amount) AS average_amount,
    MAX(e.amount) AS max_amount,
    MIN(e.amount) AS min_amount
FROM expenses e
GROUP BY e.user_id, e.category;

-- Payment Method Summary
CREATE VIEW IF NOT EXISTS payment_method_summary AS
SELECT 
    e.user_id,
    e.payment_method,
    COUNT(*) AS transaction_count,
    SUM(e.amount) AS total_amount,
    AVG(e.amount) AS average_amount
FROM expenses e
GROUP BY e.user_id, e.payment_method;

-- ====================================================
-- CREATE STORED PROCEDURES
-- ====================================================

DELIMITER //

-- Get User Statistics
CREATE PROCEDURE IF NOT EXISTS GetUserStatistics(IN p_user_id BIGINT)
BEGIN
    SELECT 
        COUNT(*) AS total_expenses,
        SUM(amount) AS total_amount,
        AVG(amount) AS average_amount,
        MAX(amount) AS max_amount,
        MIN(amount) AS min_amount
    FROM expenses
    WHERE user_id = p_user_id;
END //

-- Get Monthly Summary
CREATE PROCEDURE IF NOT EXISTS GetMonthlySummary(
    IN p_user_id BIGINT,
    IN p_year INT,
    IN p_month INT
)
BEGIN
    SELECT 
        category,
        COUNT(*) AS transaction_count,
        SUM(amount) AS total_amount,
        AVG(amount) AS average_amount,
        MAX(amount) AS max_amount
    FROM expenses
    WHERE user_id = p_user_id 
      AND YEAR(expense_date) = p_year
      AND MONTH(expense_date) = p_month
    GROUP BY category
    ORDER BY total_amount DESC;
END //

-- Clean Expired OTPs
CREATE PROCEDURE IF NOT EXISTS CleanExpiredOtps()
BEGIN
    DELETE FROM otp_verifications 
    WHERE expires_at < NOW() AND is_verified = FALSE;
END //

DELIMITER ;

-- ====================================================
-- SAMPLE DATA (Optional)
-- ====================================================

-- Sample User (password: Test@1234 hashed with BCrypt)
-- Password Hash: $2a$10$slYQmyNdGzin7olVN3P5Be3DlH.PKZbv5H8KnzzVgXXbVxzy76uDm
INSERT INTO users (username, email, password, full_name, phone_number, is_active) VALUES
('johndoe', 'john@example.com', '$2a$10$slYQmyNdGzin7olVN3P5Be3DlH.PKZbv5H8KnzzVgXXbVxzy76uDm', 'John Doe', '+91-9876543210', TRUE);

-- Sample Expenses
INSERT INTO expenses (user_id, description, amount, category, payment_method, expense_date, notes) VALUES
(1, 'Weekly Groceries', 500.00, 'Food & Groceries', 'Cash', CURDATE(), 'Weekly grocery shopping'),
(1, 'Uber to Office', 150.00, 'Transport', 'UPI', CURDATE(), 'Office commute'),
(1, 'Electricity Bill', 1200.00, 'Utilities', 'Online', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'Monthly electricity'),
(1, 'Movie Tickets', 300.00, 'Entertainment', 'Debit Card', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'Cinema'),
(1, 'Monthly Internet', 500.00, 'Utilities', 'Debit Card', DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'Internet bill');

-- ====================================================
-- VERIFY SETUP
-- ====================================================

-- Show all tables
-- SHOW TABLES;

-- Check users table
-- SELECT * FROM users;

-- Check expenses table
-- SELECT * FROM expenses;

-- Check categories table
-- SELECT * FROM categories;

-- ====================================================
-- CLEANUP SCRIPT (Use with caution!)
-- ====================================================

/*
-- To delete all data and reset:
TRUNCATE TABLE expenses;
TRUNCATE TABLE otp_verifications;
TRUNCATE TABLE password_reset_tokens;
TRUNCATE TABLE audit_logs;
TRUNCATE TABLE users;
TRUNCATE TABLE categories;

-- To drop entire database:
DROP DATABASE expense_tracker_db;
*/

-- ====================================================
-- END OF DATABASE SCHEMA
-- ====================================================
