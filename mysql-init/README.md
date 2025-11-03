# Database Initialization

This folder contains SQL scripts for initializing the AssetSphere database.

## Overview

The database uses a simplified, minimal schema with only 4 essential tables designed for clean, scalable architecture.

## Files

### 01-init.sql
Main database initialization script that:
- Creates the `asset_sphere` database
- Creates all 4 tables with proper structure
- Inserts default test users (admin, editor)
- Inserts sample categories
- Inserts sample items with stock quantities
- Defines foreign keys and indexes
- Sets up table comments for documentation

**Run first when setting up the database**

## Database Schema

### Tables Overview

```
┌──────────────┐
│    users     │ (User accounts)
├──────────────┤
│ user_id (PK) │
│ username     │
│ email        │
│ password_hash│
│ user_type    │ ENUM: admin, editor
│ active       │ 1=active, 0=inactive
│ created_at   │
│ updated_at   │
└──────────────┘

┌────────────────────┐
│    categories      │ (Item categories)
├────────────────────┤
│ category_id (PK)   │
│ name               │
│ description        │
│ created_at         │
│ updated_at         │
└────────────────────┘

┌─────────────────────┐
│      items          │ (Inventory items)
├─────────────────────┤
│ item_id (PK)        │
│ category_id (FK)    │ → categories
│ name                │
│ description         │
│ price               │
│ stock_quantity      │
│ created_at          │
│ updated_at          │
└─────────────────────┘

┌──────────────────────┐
│       logs           │ (Audit trail)
├──────────────────────┤
│ log_id (PK)          │
│ user_id (FK)         │ → users (nullable)
│ action               │ CREATE, READ, UPDATE, DELETE
│ entity_type          │ USER, CATEGORY, ITEM
│ entity_id            │
│ old_value            │ JSON
│ new_value            │ JSON
│ ip_address           │
│ created_at           │
└──────────────────────┘
```

## Detailed Table Descriptions

### users Table

**Purpose:** Store user accounts with authentication and role information

| Column | Type | Constraints | Purpose |
|--------|------|-------------|---------|
| user_id | INT | PK, AUTO_INCREMENT | Unique identifier |
| username | VARCHAR(255) | NOT NULL, UNIQUE | Login username |
| email | VARCHAR(255) | NOT NULL, UNIQUE | Email address |
| password_hash | VARCHAR(255) | NOT NULL | BCrypt hashed password |
| user_type | ENUM('admin', 'editor') | DEFAULT 'editor' | Role: admin=full access, editor=limited |
| active | INT | DEFAULT 1 | Account status: 1=active, 0=inactive |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation timestamp |
| updated_at | TIMESTAMP | AUTO_UPDATE | Last modification timestamp |

**Indexes:**
- `idx_username` on username column (for fast login lookups)
- `idx_email` on email column (for email verification)
- `idx_user_type` on user_type column (for role-based queries)

**Default Users:**
- Username: `admin`, Password: `admin123` (bcrypt: $2a$10$slYQmyNdGzin7olVN3p5Be7DMS3FS/mlyb8p1.FBcBhEp8K5qSfmG)
- Username: `editor`, Password: `editor123` (same hash for testing)

---

### categories Table

**Purpose:** Categorize items for organization and filtering

| Column | Type | Constraints | Purpose |
|--------|------|-------------|---------|
| category_id | INT | PK, AUTO_INCREMENT | Unique identifier |
| name | VARCHAR(255) | NOT NULL, UNIQUE | Category name |
| description | TEXT | NULLABLE | Optional description |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation timestamp |
| updated_at | TIMESTAMP | AUTO_UPDATE | Last modification timestamp |

**Indexes:**
- `idx_name` on name column (for search and unique constraint)

**Sample Categories:**
- Power Tools - Electric and battery-powered tools
- Hand Tools - Manual and non-powered tools
- Safety Equipment - Personal protective equipment
- Testing Equipment - Measurement and diagnostic tools
- Accessories - Tool accessories and consumables

---

### items Table

**Purpose:** Track inventory items with pricing and stock levels

| Column | Type | Constraints | Purpose |
|--------|------|-------------|---------|
| item_id | INT | PK, AUTO_INCREMENT | Unique identifier |
| category_id | INT | FK → categories.category_id, NOT NULL | Category reference |
| name | VARCHAR(255) | NOT NULL | Item name |
| description | TEXT | NULLABLE | Item details |
| price | DECIMAL(10,2) | NOT NULL | Unit price |
| stock_quantity | INT | NOT NULL, DEFAULT 0 | Current stock count |
| created_at | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | Creation timestamp |
| updated_at | TIMESTAMP | AUTO_UPDATE | Last modification timestamp |

**Indexes:**
- `idx_category_id` on category_id (for filtering by category)
- `idx_name` on name (for search)
- `idx_created_at` on created_at (for sorting)

**Foreign Keys:**
- `fk_items_category` - RESTRICT on delete, CASCADE on update

**Business Logic:**
- Stock quantity must be >= 0
- Price should be > 0 (enforced in application)
- Cannot delete category if items exist in it

---

### logs Table

**Purpose:** Audit trail for all operations - tracks who did what and when

| Column | Type | Constraints | Purpose |
|--------|------|-------------|---------|
| log_id | INT | PK, AUTO_INCREMENT | Unique log entry identifier |
| user_id | INT | FK → users.user_id, NULLABLE | User who performed action |
| action | VARCHAR(255) | NOT NULL | Operation type: CREATE, READ, UPDATE, DELETE |
| entity_type | VARCHAR(255) | NOT NULL | What was affected: USER, CATEGORY, ITEM |
| entity_id | INT | NULLABLE | ID of affected entity |
| old_value | JSON | NULLABLE | Previous value (for updates) |
| new_value | JSON | NULLABLE | New value after operation |
| ip_address | VARCHAR(45) | NULLABLE | Request IP address |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Log creation timestamp |

**Indexes:**
- `idx_user_id` on user_id (find logs by user)
- `idx_action` on action (find logs by action type)
- `idx_entity_type` on entity_type (find logs by entity)
- `idx_created_at` on created_at (sort by time)

**Foreign Keys:**
- `fk_logs_user` - SET NULL on delete, CASCADE on update (preserves logs even if user deleted)

**Example Log Entries:**

User creates item:
```json
{
  "user_id": 1,
  "action": "CREATE",
  "entity_type": "ITEM",
  "entity_id": 42,
  "old_value": null,
  "new_value": {
    "name": "DeWalt 20V Drill",
    "price": 25.99,
    "category_id": 1
  }
}
```

User updates item stock:
```json
{
  "user_id": 1,
  "action": "UPDATE",
  "entity_type": "ITEM",
  "entity_id": 42,
  "old_value": { "stock_quantity": 5 },
  "new_value": { "stock_quantity": 10 }
}
```

---

## Initialization Process

When Docker Compose starts:

1. **MySQL container starts** and initializes
2. **01-init.sql runs automatically**:
   - Creates `asset_sphere` database
   - Creates all 4 tables with proper structure
   - Inserts default users for testing
   - Inserts sample categories
   - Inserts sample items

3. **Spring Boot application connects** to the initialized database
4. **Hibernate validates** the schema (if ddl-auto=validate)

## Running Manually

To run the initialization script manually:

```bash
# Using MySQL client
mysql -h localhost -u root -p < 01-init.sql

# Or specify password
mysql -h localhost -u root -prootpassword < 01-init.sql

# Or use docker exec
docker exec -i asset-sphere-mysql mysql -u tooluser -ptoolpassword asset_sphere < 01-init.sql
```

## Verification Queries

After initialization, verify the database:

```sql
-- Check tables exist
SHOW TABLES;

-- Verify users table
DESC users;
SELECT COUNT(*) as user_count FROM users;
SELECT username, user_type, active FROM users;

-- Verify categories table
DESC categories;
SELECT COUNT(*) as category_count FROM categories;
SELECT * FROM categories LIMIT 5;

-- Verify items table
DESC items;
SELECT COUNT(*) as item_count FROM items;
SELECT i.name, c.name as category, i.price, i.stock_quantity
FROM items i
JOIN categories c ON i.category_id = c.category_id;

-- Verify logs table (should be empty initially)
DESC logs;
SELECT COUNT(*) as log_count FROM logs;

-- Check foreign key constraints
SHOW CREATE TABLE items;
SHOW CREATE TABLE logs;
```

## Resetting the Database

To completely reset the database:

```sql
-- Drop all tables
DROP TABLE IF EXISTS logs;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;
DROP DATABASE IF EXISTS asset_sphere;

-- Then run 01-init.sql to reinitialize
SOURCE 01-init.sql;
```

Or using Docker:

```bash
# Stop containers
docker-compose down

# Remove volume (deletes database)
docker volume rm assetsphere_mysql_data

# Restart containers (recreates database)
docker-compose up -d
```

## Database Connection Details

When running with Docker Compose:

| Setting | Value |
|---------|-------|
| Host | `mysql` (from within Docker network) or `localhost` |
| Port | `3306` |
| Database | `asset_sphere` |
| Admin User | `root` / `rootpassword` |
| App User | `tooluser` / `toolpassword` |

When running locally:

```
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/asset_sphere
SPRING_DATASOURCE_USERNAME=tooluser
SPRING_DATASOURCE_PASSWORD=toolpassword
```

## Data Integrity Rules

### Foreign Key Constraints
- **items.category_id** → categories.category_id
  - DELETE: RESTRICT (can't delete category with items)
  - UPDATE: CASCADE (updating category_id updates items)

- **logs.user_id** → users.user_id
  - DELETE: SET NULL (user deletion doesn't delete logs)
  - UPDATE: CASCADE (user_id changes update logs)

### Unique Constraints
- users.username - must be unique
- users.email - must be unique
- categories.name - must be unique

### Not Null Constraints
- All timestamp fields (created_at, updated_at)
- All core fields (username, password_hash, name, etc.)

## Best Practices

1. **Backups** - Always backup database before major changes
   ```bash
   mysqldump -u tooluser -p asset_sphere > backup.sql
   ```

2. **Monitoring** - Monitor logs table for audit trail
   ```sql
   SELECT DATE(created_at) as date, COUNT(*) as actions
   FROM logs
   GROUP BY DATE(created_at);
   ```

3. **Performance** - Monitor slow queries
   ```sql
   SET GLOBAL slow_query_log = 'ON';
   SET GLOBAL long_query_time = 2;
   ```

4. **Data Cleanup** - Periodically archive old logs
   ```sql
   DELETE FROM logs WHERE created_at < DATE_SUB(NOW(), INTERVAL 90 DAY);
   ```

## Troubleshooting

### Database not initializing
- Check MySQL is running: `docker-compose logs mysql`
- Verify 01-init.sql is in correct location: `/mysql-init/`
- Check permissions: `ls -la mysql-init/`

### Connection refused
- Ensure MySQL container is running: `docker ps`
- Check port 3306 is not blocked: `netstat -an | grep 3306`

### Foreign key constraint errors
- Verify referential integrity: `SHOW ENGINE INNODB STATUS;`
- Check constraint definitions: `SHOW CREATE TABLE items;`

### Data not persisting
- Check volume mount in docker-compose.yml
- Verify database user has CREATE permissions

## Related Documentation

- See `../backend/README.md` for API usage
- See `../IMPLEMENTATION_GUIDE.md` for complete system architecture
- See `../README.md` for project overview

---

**Last Updated:** 2025-11-03
**Version:** 1.0 - Simple Skeleton
