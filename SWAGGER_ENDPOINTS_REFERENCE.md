# AssetSphere API - Swagger Endpoints Reference

**Last Updated:** 2025-11-03
**API Base URL:** http://localhost:8080
**Swagger UI:** http://localhost:8080/swagger-ui/index.html

---

## Quick Links

- [Authentication Endpoints](#authentication)
- [User Management](#users)
- [Categories](#categories)
- [Items/Inventory](#items)
- [Audit Logs](#logs)
- [Default Test Users](#test-users)

---

## Authentication

### Login
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}

Response 200:
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "username": "admin",
    "email": "admin@assetsphere.com",
    "userType": "ADMIN",
    "active": 1,
    "createdAt": "2025-11-03T10:00:00",
    "updatedAt": "2025-11-03T10:00:00"
  },
  "timestamp": "2025-11-03T10:45:00"
}
```

### Logout
```
POST /api/auth/logout

Response 200:
{
  "success": true,
  "message": "Logout successful",
  "data": null,
  "timestamp": "2025-11-03T10:45:00"
}
```

---

## Users

### List All Users (Paginated)
```
GET /api/users?page=0&size=20

Response 200:
{
  "content": [
    {
      "userId": 1,
      "username": "admin",
      "email": "admin@assetsphere.com",
      "userType": "ADMIN",
      "active": 1,
      "createdAt": "2025-11-03T10:00:00",
      "updatedAt": "2025-11-03T10:00:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 2,
    "totalPages": 1
  }
}
```

### Search Users
```
GET /api/users/search?search=admin&page=0&size=20

Response 200:
Same pagination format as above
```

### Get User by ID
```
GET /api/users/{id}

Response 200:
{
  "success": true,
  "message": "Success",
  "data": {
    "userId": 1,
    "username": "admin",
    "email": "admin@assetsphere.com",
    "userType": "ADMIN",
    "active": 1,
    "createdAt": "2025-11-03T10:00:00",
    "updatedAt": "2025-11-03T10:00:00"
  },
  "timestamp": "2025-11-03T10:45:00"
}
```

### Create User (ADMIN only)
```
POST /api/users
Content-Type: application/json

{
  "username": "newuser",
  "email": "newuser@assetsphere.com",
  "passwordHash": "password123",
  "userType": "EDITOR",
  "active": 1
}

Response 201:
{
  "success": true,
  "message": "User created successfully",
  "data": {
    "userId": 3,
    "username": "newuser",
    "email": "newuser@assetsphere.com",
    "userType": "EDITOR",
    "active": 1,
    "createdAt": "2025-11-03T10:45:00",
    "updatedAt": "2025-11-03T10:45:00"
  },
  "timestamp": "2025-11-03T10:45:00"
}
```

### Update User (ADMIN only)
```
PUT /api/users/{id}
Content-Type: application/json

{
  "email": "newemail@assetsphere.com",
  "userType": "ADMIN",
  "active": 1
}

Response 200:
{
  "success": true,
  "message": "User updated successfully",
  "data": {...},
  "timestamp": "2025-11-03T10:45:00"
}
```

### Delete User (ADMIN only)
```
DELETE /api/users/{id}

Response 200:
{
  "success": true,
  "message": "User deleted successfully",
  "data": null,
  "timestamp": "2025-11-03T10:45:00"
}
```

### Change Password
```
POST /api/users/{id}/change-password
Content-Type: application/json

{
  "oldPassword": "admin123",
  "newPassword": "newpassword123"
}

Response 200:
{
  "success": true,
  "message": "Password changed successfully",
  "data": null,
  "timestamp": "2025-11-03T10:45:00"
}
```

---

## Categories

### List Categories (Paginated)
```
GET /api/categories?page=0&size=20

Response 200:
{
  "content": [
    {
      "categoryId": 1,
      "name": "Electronics",
      "description": "Electronic devices and equipment",
      "itemCount": 5,
      "createdAt": "2025-11-03T10:00:00",
      "updatedAt": "2025-11-03T10:00:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 3,
    "totalPages": 1
  }
}
```

### Get Categories List (for Dropdowns)
```
GET /api/categories/list

Response 200:
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "categoryId": 1,
      "name": "Electronics",
      "description": "Electronic devices",
      "createdAt": "2025-11-03T10:00:00",
      "updatedAt": "2025-11-03T10:00:00"
    }
  ],
  "timestamp": "2025-11-03T10:45:00"
}
```

### Search Categories
```
GET /api/categories/search?search=electronics&page=0&size=20

Response 200:
Same pagination format
```

### Get Category by ID
```
GET /api/categories/{id}

Response 200:
{
  "success": true,
  "message": "Success",
  "data": {
    "categoryId": 1,
    "name": "Electronics",
    "description": "Electronic devices",
    "itemCount": 5,
    "createdAt": "2025-11-03T10:00:00",
    "updatedAt": "2025-11-03T10:00:00"
  },
  "timestamp": "2025-11-03T10:45:00"
}
```

### Create Category (ADMIN/EDITOR)
```
POST /api/categories
Content-Type: application/json

{
  "name": "Tools",
  "description": "Hand tools and power tools"
}

Response 201:
{
  "success": true,
  "message": "Category created successfully",
  "data": {
    "categoryId": 4,
    "name": "Tools",
    "description": "Hand tools and power tools",
    "createdAt": "2025-11-03T10:45:00",
    "updatedAt": "2025-11-03T10:45:00"
  },
  "timestamp": "2025-11-03T10:45:00"
}
```

### Update Category (ADMIN/EDITOR)
```
PUT /api/categories/{id}
Content-Type: application/json

{
  "name": "Tools & Equipment",
  "description": "All tools and equipment"
}

Response 200:
{
  "success": true,
  "message": "Category updated successfully",
  "data": {...},
  "timestamp": "2025-11-03T10:45:00"
}
```

### Delete Category (ADMIN only)
```
DELETE /api/categories/{id}

Response 200:
{
  "success": true,
  "message": "Category deleted successfully",
  "data": null,
  "timestamp": "2025-11-03T10:45:00"
}

Note: Cannot delete if items exist in category
Response 400:
{
  "success": false,
  "message": "Cannot delete category with 5 items. Delete items first.",
  "data": null,
  "timestamp": "2025-11-03T10:45:00"
}
```

---

## Items

### List All Items (Paginated)
```
GET /api/items?page=0&size=20

Response 200:
{
  "content": [
    {
      "itemId": 1,
      "categoryId": 1,
      "categoryName": "Electronics",
      "name": "Laptop",
      "description": "High-performance laptop",
      "price": 999.99,
      "stockQuantity": 15,
      "inStock": true,
      "createdAt": "2025-11-03T10:00:00",
      "updatedAt": "2025-11-03T10:00:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 10,
    "totalPages": 1
  }
}
```

### Get In-Stock Items
```
GET /api/items/in-stock?page=0&size=20

Response 200:
Same format, filtered to items where stockQuantity > 0
```

### Get Items by Category
```
GET /api/items/by-category/{categoryId}?page=0&size=20&inStockOnly=false

Response 200:
Items in specified category
```

### Search Items
```
GET /api/items/search?search=laptop&categoryId=1&page=0&size=20

Response 200:
Items matching search term
```

### Get Item by ID
```
GET /api/items/{id}

Response 200:
{
  "success": true,
  "message": "Success",
  "data": {
    "itemId": 1,
    "categoryId": 1,
    "categoryName": "Electronics",
    "name": "Laptop",
    "description": "High-performance laptop",
    "price": 999.99,
    "stockQuantity": 15,
    "inStock": true,
    "createdAt": "2025-11-03T10:00:00",
    "updatedAt": "2025-11-03T10:00:00"
  },
  "timestamp": "2025-11-03T10:45:00"
}
```

### Create Item (ADMIN/EDITOR)
```
POST /api/items
Content-Type: application/json

{
  "name": "Monitor",
  "description": "27-inch 4K monitor",
  "category": {
    "categoryId": 1
  },
  "price": 399.99,
  "stockQuantity": 8
}

Response 201:
{
  "success": true,
  "message": "Item created successfully",
  "data": {
    "itemId": 11,
    "categoryId": 1,
    "categoryName": "Electronics",
    "name": "Monitor",
    "description": "27-inch 4K monitor",
    "price": 399.99,
    "stockQuantity": 8,
    "inStock": true,
    "createdAt": "2025-11-03T10:45:00",
    "updatedAt": "2025-11-03T10:45:00"
  },
  "timestamp": "2025-11-03T10:45:00"
}
```

### Update Item (ADMIN/EDITOR)
```
PUT /api/items/{id}
Content-Type: application/json

{
  "name": "Monitor - 4K",
  "price": 379.99,
  "stockQuantity": 10
}

Response 200:
{
  "success": true,
  "message": "Item updated successfully",
  "data": {...},
  "timestamp": "2025-11-03T10:45:00"
}
```

### Delete Item (ADMIN only)
```
DELETE /api/items/{id}

Response 200:
{
  "success": true,
  "message": "Item deleted successfully",
  "data": null,
  "timestamp": "2025-11-03T10:45:00"
}
```

### Increase Stock
```
POST /api/items/{id}/stock/increase?quantity=5

Response 200:
{
  "success": true,
  "message": "Stock increased successfully",
  "data": {
    "itemId": 1,
    ...
    "stockQuantity": 20,
    ...
  },
  "timestamp": "2025-11-03T10:45:00"
}
```

### Decrease Stock
```
POST /api/items/{id}/stock/decrease?quantity=3

Response 200:
{
  "success": true,
  "message": "Stock decreased successfully",
  "data": {
    "itemId": 1,
    ...
    "stockQuantity": 17,
    ...
  },
  "timestamp": "2025-11-03T10:45:00"
}

Error if quantity > current stock:
Response 400:
{
  "success": false,
  "message": "Insufficient stock. Available: 17, Requested: 20",
  "data": null,
  "timestamp": "2025-11-03T10:45:00"
}
```

---

## Logs

### List All Logs
```
GET /api/logs?page=0&size=20&action=CREATE&entityType=ITEM&userId=1

Response 200:
{
  "content": [
    {
      "logId": 1,
      "userId": 1,
      "username": "admin",
      "action": "CREATE",
      "entityType": "ITEM",
      "entityId": 1,
      "oldValue": null,
      "newValue": "{...item data...}",
      "ipAddress": "192.168.1.100",
      "createdAt": "2025-11-03T10:30:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "totalElements": 50,
    "totalPages": 3
  }
}
```

### Get Log by ID
```
GET /api/logs/{id}

Response 200:
{
  "success": true,
  "message": "Success",
  "data": {
    "logId": 1,
    "userId": 1,
    "username": "admin",
    "action": "CREATE",
    "entityType": "ITEM",
    "entityId": 1,
    "oldValue": null,
    "newValue": "{...}",
    "ipAddress": "192.168.1.100",
    "createdAt": "2025-11-03T10:30:00"
  },
  "timestamp": "2025-11-03T10:45:00"
}
```

### Get Logs for Entity
```
GET /api/logs/by-entity/ITEM/1?page=0&size=20

Response 200:
Logs for ITEM with ID 1
```

### Get Logs by Date Range
```
GET /api/logs/by-date-range?startDate=2025-11-03T00:00:00&endDate=2025-11-03T23:59:59&page=0&size=20

Response 200:
Logs within date range
```

### Get Recent Logs
```
GET /api/logs/recent?since=2025-11-03T10:00:00&page=0&size=20

Response 200:
Logs since specified timestamp
```

### Get Log Statistics
```
GET /api/logs/statistics

Response 200:
{
  "success": true,
  "message": "Success",
  "data": {
    "totalLogs": 150,
    "createActions": 45,
    "updateActions": 60,
    "deleteActions": 15,
    "userActions": 20,
    "categoryActions": 30,
    "itemActions": 100
  },
  "timestamp": "2025-11-03T10:45:00"
}
```

---

## Test Users

### Admin User
- Username: `admin`
- Password: `admin123`
- Role: `ADMIN`
- Full access to all endpoints

### Editor User
- Username: `editor`
- Password: `editor123`
- Role: `EDITOR`
- Can create/edit categories and items, but cannot delete users or categories

---

## HTTP Status Codes

- **200 OK** - Request successful
- **201 Created** - Resource created successfully
- **400 Bad Request** - Invalid input or business rule violation
- **401 Unauthorized** - Invalid credentials or session expired
- **403 Forbidden** - User lacks required permission
- **404 Not Found** - Resource not found
- **409 Conflict** - Resource already exists (e.g., duplicate username)
- **500 Internal Server Error** - Server error

---

## Error Response Format

```json
{
  "success": false,
  "message": "Error description here",
  "data": null,
  "timestamp": "2025-11-03T10:45:00"
}
```

---

## Pagination

All list endpoints support pagination:
- `page` - Zero-indexed page number (default: 0)
- `size` - Number of items per page (default: 20)

Response includes:
- `content` - Array of items
- `pageable` - Pagination metadata
  - `pageNumber` - Current page
  - `pageSize` - Size per page
  - `totalElements` - Total items
  - `totalPages` - Total pages

---

**Last Updated:** 2025-11-03
**Next Update:** After frontend integration testing
