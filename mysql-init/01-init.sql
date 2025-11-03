-- ============================================================================
-- AssetSphere: Simple Skeleton Database Initialization
-- ============================================================================
-- This script creates the minimal database structure for the AssetSphere
-- asset management system with simplified schema containing only essential tables.
--
-- Tables:
--   - users: User accounts (admin, editor roles)
--   - categories: Item categories
--   - items: Inventory items
--   - logs: Audit trail for operations
-- ============================================================================

CREATE DATABASE IF NOT EXISTS asset_sphere;
USE asset_sphere;

-- ============================================================================
-- Table: users
-- Purpose: Store user accounts with authentication and role information
-- ============================================================================
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY COMMENT 'Unique user identifier',
    username VARCHAR(255) NOT NULL UNIQUE COMMENT 'Login username',
    email VARCHAR(255) NOT NULL UNIQUE COMMENT 'User email address',
    password_hash VARCHAR(255) NOT NULL COMMENT 'Hashed password for authentication',
    user_type ENUM('admin', 'editor') NOT NULL DEFAULT 'editor' COMMENT 'User role: admin (full access) or editor (limited access)',
    active TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'Account status: 1=active, 0=inactive',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Account creation timestamp',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',

    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_user_type (user_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='User accounts with authentication and role management';

-- ============================================================================
-- Table: categories
-- Purpose: Item categorization for organization and filtering
-- ============================================================================
CREATE TABLE IF NOT EXISTS categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY COMMENT 'Unique category identifier',
    name VARCHAR(255) NOT NULL UNIQUE COMMENT 'Category name',
    description TEXT COMMENT 'Optional category description',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Category creation timestamp',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',

    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Item categories for organization and filtering';

-- ============================================================================
-- Table: items
-- Purpose: Inventory items with category association and stock tracking
-- ============================================================================
CREATE TABLE IF NOT EXISTS items (
    item_id INT AUTO_INCREMENT PRIMARY KEY COMMENT 'Unique item identifier',
    category_id INT NOT NULL COMMENT 'Foreign key to categories table',
    name VARCHAR(255) NOT NULL COMMENT 'Item name/title',
    description TEXT COMMENT 'Detailed item description',
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT 'Unit price of the item',
    stock_quantity INT NOT NULL DEFAULT 0 COMMENT 'Current quantity in stock',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Item creation timestamp',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',

    CONSTRAINT fk_items_category FOREIGN KEY (category_id)
        REFERENCES categories(category_id) ON DELETE RESTRICT ON UPDATE CASCADE,

    INDEX idx_category_id (category_id),
    INDEX idx_name (name),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Inventory items with category association and stock tracking';

-- ============================================================================
-- Table: logs
-- Purpose: Audit trail for all system operations
-- ============================================================================
CREATE TABLE IF NOT EXISTS logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY COMMENT 'Unique log entry identifier',
    user_id INT COMMENT 'Foreign key to users table (user who performed action)',
    action VARCHAR(255) NOT NULL COMMENT 'Action performed: CREATE, READ, UPDATE, DELETE',
    entity_type VARCHAR(255) NOT NULL COMMENT 'Type of entity affected: USER, CATEGORY, ITEM',
    entity_id INT COMMENT 'ID of the affected entity',
    old_value JSON COMMENT 'Previous value before update (for updates)',
    new_value JSON COMMENT 'New value after operation',
    ip_address VARCHAR(45) COMMENT 'IP address of the request',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Log entry creation timestamp',

    CONSTRAINT fk_logs_user FOREIGN KEY (user_id)
        REFERENCES users(user_id) ON DELETE SET NULL ON UPDATE CASCADE,

    INDEX idx_user_id (user_id),
    INDEX idx_action (action),
    INDEX idx_entity_type (entity_type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Audit trail for all system operations and changes';

-- ============================================================================
-- Create initial admin user and sample data
-- Note: Use the API to create users with proper password hashing
-- curl -X POST 'http://localhost:8080/api/users' \
--   -H 'Content-Type: application/json' \
--   -d '{"username":"admin","email":"admin@assetsphere.local","passwordHash":"admin123","userType":"ADMIN"}'
-- curl -X POST 'http://localhost:8080/api/users' \
--   -H 'Content-Type: application/json' \
--   -d '{"username":"editor","email":"editor@assetsphere.local","passwordHash":"editor123","userType":"EDITOR"}'
-- ============================================================================
-- Note: Initial users table is empty - create them via API

-- ============================================================================
-- Create sample categories
-- ============================================================================
INSERT INTO categories (name, description)
VALUES
    ('Power Tools', 'Electric and battery-powered tools'),
    ('Hand Tools', 'Manual and non-powered tools'),
    ('Safety Equipment', 'Personal protective equipment and safety gear'),
    ('Testing Equipment', 'Measurement and diagnostic tools'),
    ('Accessories', 'Tool accessories and consumables')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- ============================================================================
-- Create sample items
-- ============================================================================
INSERT INTO items (category_id, name, description, price, stock_quantity, created_at, updated_at)
SELECT c.category_id, 'DeWalt 20V Cordless Drill', 'Professional grade cordless drill', 25.00, 5, NOW(), NOW()
FROM categories c WHERE c.name = 'Power Tools'
UNION ALL
SELECT c.category_id, 'Stanley Hammer Set', 'Set of 3 hammers (claw, ball-peen, rubber)', 15.00, 8, NOW(), NOW()
FROM categories c WHERE c.name = 'Hand Tools'
UNION ALL
SELECT c.category_id, 'Safety Helmet', 'ANSI-certified hard hat yellow', 5.00, 20, NOW(), NOW()
FROM categories c WHERE c.name = 'Safety Equipment'
UNION ALL
SELECT c.category_id, 'Digital Multimeter', 'Auto-ranging digital multimeter with data logging', 35.00, 3, NOW(), NOW()
FROM categories c WHERE c.name = 'Testing Equipment'
UNION ALL
SELECT c.category_id, 'Tool Bag', 'Heavy-duty canvas tool carrying bag', 12.00, 10, NOW(), NOW()
FROM categories c WHERE c.name = 'Accessories'
ON DUPLICATE KEY UPDATE stock_quantity = VALUES(stock_quantity);

-- ============================================================================
-- Sample Data Inserted Successfully
-- ============================================================================
-- Users: admin, editor
-- Categories: 5
-- Items: 5
-- ============================================================================
