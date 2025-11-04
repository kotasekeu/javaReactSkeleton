# API Integration Guide

Quick reference for using the AssetSphere REST API.

## Base URL

- **Development:** http://localhost:8080
- **Production:** https://api.yourdomain.com

## Authentication

**Login:**
```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**For protected endpoints, include:**
```
X-User-Type: ADMIN
```
or
```
X-User-Type: EDITOR
```

## Quick Examples

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

### List Items
```bash
curl http://localhost:8080/api/items?page=0&size=10
```

### Search Items
```bash
curl "http://localhost:8080/api/items/search?search=drill&page=0&size=10"
```

### Create Item (requires EDITOR+)
```bash
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -H "X-User-Type: EDITOR" \
  -d '{
    "name":"DeWalt Drill",
    "price":99.99,
    "stockQuantity":5,
    "category":{"categoryId":1}
  }'
```

### Delete Item (requires ADMIN)
```bash
curl -X DELETE http://localhost:8080/api/items/1 \
  -H "X-User-Type: ADMIN"
```

## API Documentation

**Interactive API docs:** http://localhost:8080/swagger-ui/

All endpoints and response formats are documented in Swagger UI.

## Key Endpoints

| Resource | Method | Endpoint |
|----------|--------|----------|
| Auth | POST | /api/auth/login |
| Users | GET | /api/users |
| Users | POST | /api/users (ADMIN) |
| Categories | GET | /api/categories |
| Categories | POST | /api/categories (EDITOR+) |
| Items | GET | /api/items |
| Items | GET | /api/items/search |
| Items | POST | /api/items (EDITOR+) |
| Items | DELETE | /api/items/{id} (ADMIN) |

**Full endpoint list:** See Swagger UI at http://localhost:8080/swagger-ui/

## JavaScript Example

```javascript
// Login
const login = await fetch('http://localhost:8080/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ username: 'admin', password: 'admin123' })
});
const user = (await login.json()).data;

// Get items
const items = await fetch('http://localhost:8080/api/items?page=0&size=10');
const data = await items.json();

// Create item
const create = await fetch('http://localhost:8080/api/items', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'X-User-Type': user.userType
  },
  body: JSON.stringify({
    name: 'New Item',
    price: 29.99,
    stockQuantity: 10,
    category: { categoryId: 1 }
  })
});
```

## Important Notes

- **Category nesting:** Items require `category: { categoryId: 1 }` (nested object)
- **Authorization:** DELETE operations require X-User-Type header with ADMIN value
- **Pagination:** Pages are 0-indexed, default size 10, max 100
- **Search:** Case-insensitive LIKE search on name and description fields

## Response Format

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { /* response data */ },
  "timestamp": "2024-01-15T10:30:00"
}
```

For errors, `success` will be `false` with error message.

## See Also

- [../backend/README.md](../backend/README.md) - Backend architecture
- Swagger UI: http://localhost:8080/swagger-ui/ (complete API reference)
