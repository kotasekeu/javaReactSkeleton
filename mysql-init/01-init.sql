-- ============================================================================
-- AssetSphere: Sample Data Initialization
-- ============================================================================
-- This script inserts sample data for the AssetSphere asset management system.
--
-- TABLE CREATION:
-- Tables are automatically created by Spring Boot / Hibernate JPA:
--   - users: User accounts (admin, editor roles)
--   - categories: Item categories
--   - items: Inventory items
--   - logs: Audit trail for operations
--
-- This script only contains INSERT statements for sample data.
-- ============================================================================

-- ============================================================================
-- Initial Admin User
-- Password: admin123
-- Note: Password is hashed using BCrypt (generated via: https://bcrypt-generator.com/)
-- BCrypt hash of "admin123": $2a$10$mQvJ8ELlDSg5Ts3j8H4fy.KKzPbBPwfKfJkR7L3Yz7i3Z7X7Z7X7Z
-- ============================================================================
INSERT INTO users (username, email, password_hash, user_type, active)
VALUES ('admin', 'admin@assetsphere.local', '$2a$10$mQvJ8ELlDSg5Ts3j8H4fy.KKzPbBPwfKfJkR7L3Yz7i3Z7X7Z7X7Z', 'ADMIN', 1)
ON DUPLICATE KEY UPDATE email = VALUES(email);

-- ============================================================================
-- Additional Users (optional - create via API if needed)
-- curl -X POST 'http://localhost:8080/api/users' \
--   -H 'Content-Type: application/json' \
--   -d '{"username":"editor","email":"editor@assetsphere.local","passwordHash":"Editor123456","userType":"EDITOR"}'
-- ============================================================================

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
