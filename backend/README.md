# Backend - REST API Server

This is the backend server that powers the AssetSphere application. It handles all data operations and provides an API for the frontend applications to communicate with.

## What Does This Do?

The backend is a web server that:
- **Stores data** in MySQL database
- **Provides API endpoints** for frontends to get/create/update/delete data
- **Handles authentication** - checks if users are logged in
- **Checks permissions** - ensures ADMIN users can delete, EDITOR users cannot
- **Validates data** - makes sure prices are positive, passwords are strong, etc.

## Quick Start

### Using Docker Compose (Recommended)
```bash
docker-compose up -d
# Backend runs at http://localhost:8080
```

### Local Development
```bash
cd backend
./mvnw spring-boot:run
# Backend runs at http://localhost:8080
```

## Testing the API

Open http://localhost:8080/swagger-ui/ in your browser.

This shows **all available endpoints** with examples. You can test endpoints directly from the browser.

## Project Structure

```
backend/
├── src/main/java/com/toolrental/
│   ├── controller/              # API endpoints (what frontends call)
│   ├── service/                 # Business logic (how things work)
│   ├── entity/                  # Database tables (what data looks like)
│   ├── repository/              # Database queries (auto-generated)
│   ├── dto/                     # API response format (what to send back)
│   ├── config/                  # Settings & security
│   ├── exception/               # Error handling
│   └── ToolRentalApplication.java
├── src/main/resources/
│   └── application.properties   # Database & server settings
├── pom.xml                      # Dependencies (libraries)
└── README.md
```

## Project Files Explained

### Key Folders

#### `entity/` - Database Tables
**What:** Defines what data looks like in the database
**Example:** `User.java` defines that users have username, email, password

**When to edit:** When you need to add a new field to the database (like "phone number" to users)

#### `controller/` - API Endpoints
**What:** Defines the API endpoints (URLs) that frontends call
**Example:** `ItemController.java` defines `/api/items` endpoints

**When to edit:** When you need to add a new API endpoint or change an existing one

#### `service/` - Business Logic
**What:** Contains the actual logic for operations
**Example:** `ItemService.java` has logic for "add new item", "search items", etc.

**When to edit:** When you need to change how operations work (like validation rules)

#### `repository/` - Database Queries
**What:** Interfaces that automatically fetch/save data from database
**Note:** You usually don't edit these - Spring Data JPA generates database queries automatically

#### `dto/` - Data Format
**What:** Defines the format of data sent to/from the API
**Example:** `ItemDto.java` says the API returns items with: id, name, price, category, stock
**Important:** This controls what data the frontend receives

**When to edit:** When you change what fields the frontend needs (add/remove columns)

#### `config/` - Settings
**What:** Configures security, database connection, API documentation
**Note:** Usually don't need to edit unless changing security or database settings

#### `pom.xml` - Dependencies
**What:** List of all libraries/tools the project uses
**Example:** Includes Spring Boot, MySQL driver, validation libraries

**When to edit:** When you need to add a new library (rare)

### Configuration Files

#### `application.properties`
**What:** Settings for the application
**Key settings:**
- Database connection URL
- Database username/password
- Which port to run on (8080)
- Logging level

**When to edit:** When you change database, passwords, or port

#### `src/main/resources/`
**What:** Static files and configs
**Contains:** `application.properties`

## API Endpoints

**Base URL:** `http://localhost:8080`

### Login
```bash
POST /api/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```

### Users
- `GET /api/users` - List all users
- `POST /api/users` - Create user (ADMIN only)
- `GET /api/users/{id}` - Get one user
- `PUT /api/users/{id}` - Update user (ADMIN only)
- `DELETE /api/users/{id}` - Delete user (ADMIN only)

### Categories
- `GET /api/categories` - List all categories
- `POST /api/categories` - Create category (EDITOR+)
- `GET /api/categories/{id}` - Get one category
- `PUT /api/categories/{id}` - Update category (EDITOR+)
- `DELETE /api/categories/{id}` - Delete category (ADMIN only)

### Items
- `GET /api/items` - List all items
- `POST /api/items` - Create item (EDITOR+)
- `GET /api/items/{id}` - Get one item
- `PUT /api/items/{id}` - Update item (EDITOR+)
- `DELETE /api/items/{id}` - Delete item (ADMIN only)
- `GET /api/items/search` - Search items

**Complete API docs:** http://localhost:8080/swagger-ui/

## Common Changes

### Add a New Field to Users
1. Edit: `entity/User.java` - add the field
2. Edit: `dto/UserDto.java` - include it in API responses
3. Restart backend
4. Database table updates automatically

Example: Add "phone" field
```java
// In User.java
private String phone;

// In UserDto.java
private String phone;
```

### Add a New API Endpoint
1. Edit: `controller/ItemController.java` - add the endpoint method
2. Restart backend
3. Endpoint appears in Swagger UI at http://localhost:8080/swagger-ui/

### Change Validation Rules
1. Edit: `service/ItemService.java` - modify validation logic
2. Restart backend

### Change Database Settings
1. Edit: `application.properties`
2. Update URL, username, password as needed
3. Restart backend

## Common Issues

### "Cannot connect to database"
Check `application.properties`:
- Is `spring.datasource.url` correct?
- Are username/password correct?
- Is MySQL running?

### "Port 8080 already in use"
```bash
# Find what's using port 8080
lsof -ti:8080 | xargs kill -9

# Or use a different port in application.properties
server.port=8081
```

### API endpoint not working
- Check http://localhost:8080/swagger-ui/ - is it listed there?
- Check browser console for error messages
- Check backend logs: `docker-compose logs backend`

### Changes not taking effect
Backend needs to restart after code changes:
```bash
# If using Docker
docker-compose restart backend

# If running locally
Stop backend (Ctrl+C) and restart: ./mvnw spring-boot:run
```

## Debugging

### View Backend Logs
```bash
docker-compose logs backend -f
```

### Test Endpoints with curl
```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# List items
curl http://localhost:8080/api/items

# Create item
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -H "X-User-Type: EDITOR" \
  -d '{
    "name":"New Item",
    "price":29.99,
    "stockQuantity":5,
    "category":{"categoryId":1}
  }'
```

## How It All Works Together

1. **Frontend** sends request to `/api/items`
2. **Controller** receives request → calls service
3. **Service** does validation and business logic
4. **Repository** automatically fetches from database
5. **Entity** (database table) provides the data
6. **DTO** formats data for frontend response
7. **Frontend** receives and displays data

## File Reference

| File | Purpose | Edit When |
|------|---------|-----------|
| `entity/*.java` | Database tables | Add/remove database fields |
| `controller/*.java` | API endpoints | Add/change API routes |
| `service/*.java` | Business logic | Change validation or logic |
| `repository/*.java` | Database queries | Rarely - auto-generated |
| `dto/*.java` | API response format | Add/remove fields in responses |
| `config/*.java` | Settings & security | Rarely |
| `application.properties` | Configuration | Database, port, settings |
| `pom.xml` | Dependencies | Add libraries |

## Resources

- **API Testing:** http://localhost:8080/swagger-ui/
- **Complete API Reference:** [docs/API_INTEGRATION.md](../docs/API_INTEGRATION.md)
- **Development Setup:** [docs/DEVELOPMENT_SETUP.md](../docs/DEVELOPMENT_SETUP.md)
- **Deployment:** [docs/DEPLOYMENT.md](../docs/DEPLOYMENT.md)

## Next Steps

1. Start backend with `docker-compose up -d`
2. Open http://localhost:8080/swagger-ui/
3. Test some endpoints
4. Read the code in `controller/` to understand how endpoints work
5. Make your first change - try adding a new field to an entity

---

For non-technical questions like "why do we have DTOs?", just know:
- **Entities** = what's in the database
- **DTOs** = what we send to frontends (sometimes different)
- This separation keeps internal database structure separate from API format
