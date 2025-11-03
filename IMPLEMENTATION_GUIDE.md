# AssetSphere - Complete Implementation Guide

## Overview

This guide provides step-by-step instructions to complete the refactoring of AssetSphere into a simplified, well-documented skeleton architecture. The project demonstrates best practices for a modern web application with separate API backend, customer frontend, and admin dashboard.

## Project Status

✅ **Completed:**
- Database schema simplified to 4 essential tables
- Entity classes created: User, Category, Item, Log
- Repositories created: UserRepository, CategoryRepository, ItemRepository, LogRepository

⏳ **In Progress & Remaining:**
- Service layer implementation
- REST Controller implementation
- Frontend updates
- Documentation completion

---

## PHASE 1: Backend Services Implementation

### UserService
Create `/backend/src/main/java/com/toolrental/service/UserService.java`

**Key Methods:**
- `getAllUsers(Pageable)` - Get all active users paginated
- `getUserById(Integer)` - Get user by ID
- `createUser(User)` - Create new user with password hashing
- `updateUser(Integer, User)` - Update user details
- `deleteUser(Integer)` - Soft delete user (set active=0)
- `getUserByUsername(String)` - Find user by username
- `getUserByEmail(String)` - Find user by email
- `searchUsers(String, Pageable)` - Search by username/email
- `changePassword(Integer, String)` - Change user password with bcrypt
- `authenticateUser(String, String)` - Login validation

**Dependencies:** UserRepository, PasswordEncoder (BCrypt)

**Validation:**
- Username must be 3-255 characters
- Email must be valid format
- Password minimum 6 characters (for changes)
- Check for duplicate username/email before create/update

---

### CategoryService
Create `/backend/src/main/java/com/toolrental/service/CategoryService.java`

**Key Methods:**
- `getAllCategories(Pageable)` - Get all categories paginated
- `getCategoryById(Integer)` - Get category by ID
- `createCategory(Category)` - Create new category
- `updateCategory(Integer, Category)` - Update category
- `deleteCategory(Integer)` - Soft delete category
- `searchCategories(String, Pageable)` - Search by name/description
- `getCategoriesList()` - Get all categories as list (for dropdowns)

**Dependencies:** CategoryRepository, ItemRepository

**Validation:**
- Category name must be 2-255 characters
- Category name must be unique
- Cannot delete category if items exist (check ItemRepository)

---

### ItemService
Create `/backend/src/main/java/com/toolrental/service/ItemService.java`

**Key Methods:**
- `getAllItems(Pageable)` - Get all items paginated
- `getItemById(Integer)` - Get item by ID
- `getItemsInStock(Pageable)` - Get items with quantity > 0
- `getItemsByCategory(Integer, Pageable)` - Get items in category
- `getItemsInStockByCategory(Integer, Pageable)` - Get in-stock items in category
- `createItem(Item)` - Create new item
- `updateItem(Integer, Item)` - Update item
- `deleteItem(Integer)` - Soft delete item
- `searchItems(String, Pageable)` - Search by name/description
- `decreaseStock(Integer, Integer)` - Decrease stock quantity
- `increaseStock(Integer, Integer)` - Increase stock quantity

**Dependencies:** ItemRepository, CategoryRepository

**Validation:**
- Item name must be 2-255 characters
- Price must be > 0
- Stock quantity must be >= 0
- Category must exist

---

### LogService
Create `/backend/src/main/java/com/toolrental/service/LogService.java`

**Key Methods:**
- `getAllLogs(Pageable)` - Get all logs paginated
- `getLogById(Integer)` - Get log by ID
- `getLogsByAction(String, Pageable)` - Get logs by action
- `getLogsByEntity(String, Integer, Pageable)` - Get logs for specific entity
- `getLogsByUser(Integer, Pageable)` - Get logs by user
- `getLogsByDateRange(LocalDateTime, LocalDateTime, Pageable)` - Date range query
- `createLog(Log)` - Create new log entry
- `logUserAction(User, String, String, Integer)` - Helper to log user action
- `logUserAction(User, String, String, Integer, String, String)` - With old/new values

**Dependencies:** LogRepository

**Helper Method:**
- Automatically set createdAt and userId when creating logs

---

## PHASE 2: REST Controllers Implementation

### HealthController
Create `/backend/src/main/java/com/toolrental/controller/HealthController.java`

**Endpoint:**
- `GET /api/health` - Returns status message
  - Response: `ApiResponse<String>` with message "Application is running"

---

### AuthController
Create `/backend/src/main/java/com/toolrental/controller/AuthController.java`

**Endpoints:**
- `POST /api/auth/login` - Login with username and password
  - Request body: `{ "username": "string", "password": "string" }`
  - Response: `ApiResponse<UserDto>` with user info (without password)
  - HTTP 401 if invalid credentials

- `POST /api/auth/logout` - Logout (optional, if using sessions)
  - Response: `ApiResponse<String>` with success message

**Dependencies:** UserService, PasswordEncoder

---

### UserController
Create `/backend/src/main/java/com/toolrental/controller/UserController.java`

**Base Path:** `/api/users`

**Endpoints:**
- `GET /` - Get all users paginated
  - Query params: `page`, `size`, `sort`
  - Response: `Page<UserDto>`

- `GET /search` - Search users
  - Query params: `search`, `page`, `size`
  - Response: `Page<UserDto>`

- `GET /{id}` - Get user by ID
  - Response: `ApiResponse<UserDto>`

- `POST /` - Create user (ADMIN only)
  - Request body: User object with password
  - Response: `ApiResponse<UserDto>`

- `PUT /{id}` - Update user (ADMIN only)
  - Request body: Updated user fields
  - Response: `ApiResponse<UserDto>`

- `DELETE /{id}` - Delete user (ADMIN only)
  - Response: `ApiResponse<String>` with success message

- `POST /{id}/change-password` - Change password
  - Request body: `{ "oldPassword": "string", "newPassword": "string" }`
  - Response: `ApiResponse<String>` with success message

---

### CategoryController
Create `/backend/src/main/java/com/toolrental/controller/CategoryController.java`

**Base Path:** `/api/categories`

**Endpoints:**
- `GET /` - Get all categories paginated
  - Query params: `page`, `size`, `sort`
  - Response: `Page<CategoryDto>`

- `GET /list` - Get all categories as list
  - Response: `ApiResponse<List<CategoryDto>>`

- `GET /search` - Search categories
  - Query params: `search`, `page`, `size`
  - Response: `Page<CategoryDto>`

- `GET /{id}` - Get category by ID
  - Response: `ApiResponse<CategoryDto>`

- `POST /` - Create category (ADMIN/EDITOR only)
  - Request body: Category object
  - Response: `ApiResponse<CategoryDto>`

- `PUT /{id}` - Update category (ADMIN/EDITOR only)
  - Request body: Updated fields
  - Response: `ApiResponse<CategoryDto>`

- `DELETE /{id}` - Delete category (ADMIN only)
  - Response: `ApiResponse<String>` with success message

---

### ItemController
Create `/backend/src/main/java/com/toolrental/controller/ItemController.java`

**Base Path:** `/api/items`

**Endpoints:**
- `GET /` - Get all items paginated
  - Query params: `page`, `size`, `sort`
  - Response: `Page<ItemDto>`

- `GET /in-stock` - Get items in stock
  - Query params: `page`, `size`, `sort`
  - Response: `Page<ItemDto>`

- `GET /by-category/{categoryId}` - Get items by category
  - Query params: `page`, `size`, `inStockOnly=true/false`
  - Response: `Page<ItemDto>`

- `GET /search` - Search items
  - Query params: `search`, `categoryId` (optional), `page`, `size`
  - Response: `Page<ItemDto>`

- `GET /{id}` - Get item by ID
  - Response: `ApiResponse<ItemDto>`

- `POST /` - Create item (ADMIN/EDITOR only)
  - Request body: Item object
  - Response: `ApiResponse<ItemDto>`

- `PUT /{id}` - Update item (ADMIN/EDITOR only)
  - Request body: Updated fields
  - Response: `ApiResponse<ItemDto>`

- `DELETE /{id}` - Delete item (ADMIN only)
  - Response: `ApiResponse<String>` with success message

- `POST /{id}/stock/decrease` - Decrease stock
  - Query params: `quantity`
  - Response: `ApiResponse<ItemDto>`

- `POST /{id}/stock/increase` - Increase stock
  - Query params: `quantity`
  - Response: `ApiResponse<ItemDto>`

---

### LogController
Create `/backend/src/main/java/com/toolrental/controller/LogController.java`

**Base Path:** `/api/logs`

**Endpoints:**
- `GET /` - Get all logs paginated
  - Query params: `page`, `size`, `action`, `entityType`, `userId`
  - Response: `Page<LogDto>`

- `GET /{id}` - Get log by ID
  - Response: `ApiResponse<LogDto>`

- `GET /by-entity/{entityType}/{entityId}` - Get logs for specific entity
  - Query params: `page`, `size`
  - Response: `Page<LogDto>`

- `GET /statistics` - Get log statistics
  - Response: `ApiResponse<Map<String, Long>>` with counts by action/type

---

## PHASE 3: Data Transfer Objects (DTOs)

### UserDto
```java
public class UserDto {
    private Integer userId;
    private String username;
    private String email;
    private UserType userType;
    private Integer active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### CategoryDto
```java
public class CategoryDto {
    private Integer categoryId;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long itemCount; // Optional: count of items in category
}
```

### ItemDto
```java
public class ItemDto {
    private Integer itemId;
    private Integer categoryId;
    private String categoryName;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stockQuantity;
    private Boolean inStock; // true if stockQuantity > 0
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### LogDto
```java
public class LogDto {
    private Integer logId;
    private Integer userId;
    private String username; // From User entity
    private String action;
    private String entityType;
    private Integer entityId;
    private String oldValue;
    private String newValue;
    private String ipAddress;
    private LocalDateTime createdAt;
}
```

---

## PHASE 4: Security & Configuration

### Updates to SecurityConfig
- Disable CSRF for API endpoints (POST, PUT, DELETE)
- Allow CORS from localhost:3000 and localhost:3001
- Permit all HTTP requests (development mode)
- Configure password encoder (BCryptPasswordEncoder)

### Updates to OpenApiConfig
- Update API title: "AssetSphere - Simple Skeleton"
- Add tags for each controller group
- Add example requests/responses for endpoints
- Define servers: localhost:8080 (dev), production URL

---

## PHASE 5: Testing Checklist

### Health Check
- [ ] GET /api/health returns 200 with success message

### User Operations
- [ ] POST /api/users - Create user
- [ ] GET /api/users - List all users
- [ ] GET /api/users/{id} - Get user by ID
- [ ] PUT /api/users/{id} - Update user
- [ ] DELETE /api/users/{id} - Delete user
- [ ] POST /api/auth/login - Login with credentials
- [ ] POST /api/users/{id}/change-password - Change password

### Category Operations
- [ ] POST /api/categories - Create category
- [ ] GET /api/categories - List all categories
- [ ] GET /api/categories/list - Get categories as list
- [ ] GET /api/categories/{id} - Get category by ID
- [ ] PUT /api/categories/{id} - Update category
- [ ] DELETE /api/categories/{id} - Delete category

### Item Operations
- [ ] POST /api/items - Create item
- [ ] GET /api/items - List all items
- [ ] GET /api/items/in-stock - List items in stock
- [ ] GET /api/items/by-category/{categoryId} - Items by category
- [ ] GET /api/items/{id} - Get item by ID
- [ ] PUT /api/items/{id} - Update item
- [ ] DELETE /api/items/{id} - Delete item
- [ ] POST /api/items/{id}/stock/decrease - Decrease stock
- [ ] POST /api/items/{id}/stock/increase - Increase stock

### Logging
- [ ] GET /api/logs - List logs
- [ ] GET /api/logs/{id} - Get log by ID
- [ ] GET /api/logs/by-entity/{entityType}/{entityId} - Entity logs

### API Documentation
- [ ] Swagger UI accessible at /swagger-ui/index.html
- [ ] OpenAPI spec available at /v3/api-docs

---

## Database Verification

Run these SQL queries to verify schema is correct:

```sql
-- Verify tables exist
SHOW TABLES;

-- Verify users table
DESC users;

-- Verify categories table
DESC categories;

-- Verify items table with foreign key
DESC items;
SHOW CREATE TABLE items;

-- Verify logs table with foreign key
DESC logs;
SHOW CREATE TABLE logs;

-- Verify sample data
SELECT * FROM users;
SELECT * FROM categories;
SELECT * FROM items;
```

### Default Test Credentials
- **Admin User:** username=`admin`, password=`admin123` (bcrypt hashed)
- **Editor User:** username=`editor`, password=`editor123` (bcrypt hashed)

---

## Documentation Files

Create/Update these README files in each folder:

1. **`/` - Project Root** - Project overview, setup, running locally
2. **`/backend` - Backend API** - Java/Spring Boot setup, endpoints, architecture
3. **`/customer-frontend` - Customer UI** - React setup, features, filtering
4. **`/admin-frontend` - Admin Dashboard** - React/Material-UI setup, CRUD operations
5. **`/mysql-init` - Database** - Schema description, tables, initialization
6. **`/docker` or docker-compose** - Docker setup, services, networking

---

## Code Comments Guidelines

Add JavaDoc comments to all public methods:
- Description of what the method does
- @param descriptions for parameters
- @return description of return value
- @throws for exceptions (if applicable)

Example:
```java
/**
 * Get all items in stock with pagination
 *
 * @param pageable pagination information (page, size, sort)
 * @return Page of items with quantity > 0
 */
public Page<Item> getItemsInStock(Pageable pageable) {
    // Implementation
}
```

---

## Next Steps

1. **Create Services** - Implement all service classes with business logic
2. **Create Controllers** - Implement REST controllers with endpoints
3. **Create DTOs** - Create data transfer objects for API responses
4. **Update Configuration** - Finalize security and OpenAPI config
5. **Create READMEs** - Document each component thoroughly
6. **Frontend Updates** - Simplify UI, add category filters
7. **Testing** - Test all endpoints using Swagger or Postman
8. **Documentation** - Add inline code comments and API documentation

---

## Troubleshooting

### Database Issues
- Verify MySQL is running on port 3306
- Check SPRING_DATASOURCE_URL environment variable
- Ensure database `asset_sphere` exists

### API Not Responding
- Check Spring Boot application is running on port 8080
- Verify API_BASE_URL in frontend config
- Check CORS configuration in SecurityConfig

### Login Issues
- Verify user exists in database with correct password hash
- Password must match BCrypt hash format

---

## Architecture Diagram

```
                    ┌─────────────────────┐
                    │  Customer Frontend  │
                    │  (React, Port 3000) │
                    └──────────┬──────────┘
                               │
                               │ HTTP/REST
                               ▼
        ┌──────────────────────────────────────────┐
        │  Spring Boot Backend API (Port 8080)     │
        │                                          │
        │  ┌────────────────────────────────────┐  │
        │  │      REST Controllers               │  │
        │  │  - AuthController                  │  │
        │  │  - UserController                  │  │
        │  │  - CategoryController              │  │
        │  │  - ItemController                  │  │
        │  │  - LogController                   │  │
        │  └────────────────────────────────────┘  │
        │                    │                     │
        │  ┌────────────────────────────────────┐  │
        │  │      Service Layer                  │  │
        │  │  - UserService                     │  │
        │  │  - CategoryService                 │  │
        │  │  - ItemService                     │  │
        │  │  - LogService                      │  │
        │  └────────────────────────────────────┘  │
        │                    │                     │
        │  ┌────────────────────────────────────┐  │
        │  │    Repository (Data Access)        │  │
        │  │  - UserRepository                  │  │
        │  │  - CategoryRepository              │  │
        │  │  - ItemRepository                  │  │
        │  │  - LogRepository                   │  │
        │  └────────────────────────────────────┘  │
        │                    │                     │
        └────────────────────┼─────────────────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │   MySQL 8.0     │
                    │  asset_sphere   │
                    │                 │
                    │  - users        │
                    │  - categories   │
                    │  - items        │
                    │  - logs         │
                    └─────────────────┘

                    ┌─────────────────────┐
                    │  Admin Frontend     │
                    │ (React+MUI Port 3001)
                    └──────────┬──────────┘
                               │
                               └──→ (same API as above)
```

---

**Last Updated:** 2025-11-03
**Version:** 1.0 - Simple Skeleton Architecture
