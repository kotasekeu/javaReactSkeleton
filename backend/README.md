# AssetSphere Backend API

Spring Boot REST API for the AssetSphere asset management system.

## Overview

This is a simplified, production-ready backend API built with Spring Boot 3.1.5 that provides REST endpoints for user management, category management, inventory item tracking, and audit logging.

## Features

✅ **Core Features:**
- User authentication (login/logout) with password hashing
- User management (CRUD operations)
- Category management (CRUD operations)
- Item inventory management (CRUD operations)
- Stock quantity tracking
- Audit logging for all operations
- Role-based access control (Admin/Editor)
- Full API documentation with Swagger/OpenAPI

✅ **Technical Features:**
- Spring Boot 3.1.5 with Spring Data JPA
- MySQL 8.0 database integration
- BCrypt password hashing
- Input validation with Jakarta Validation
- Global exception handling
- CORS support for frontend applications
- Pagination and search capabilities
- RESTful API design

## Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/toolrental/
│   │   │   ├── ToolRentalApplication.java      # Application entry point
│   │   │   ├── controller/                     # REST API endpoints
│   │   │   │   ├── HealthController.java
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── UserController.java
│   │   │   │   ├── CategoryController.java
│   │   │   │   ├── ItemController.java
│   │   │   │   └── LogController.java
│   │   │   ├── service/                        # Business logic
│   │   │   │   ├── UserService.java
│   │   │   │   ├── CategoryService.java
│   │   │   │   ├── ItemService.java
│   │   │   │   └── LogService.java
│   │   │   ├── repository/                     # Data access layer
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── CategoryRepository.java
│   │   │   │   ├── ItemRepository.java
│   │   │   │   └── LogRepository.java
│   │   │   ├── entity/                         # JPA entities
│   │   │   │   ├── User.java
│   │   │   │   ├── Category.java
│   │   │   │   ├── Item.java
│   │   │   │   └── Log.java
│   │   │   ├── dto/                            # Data transfer objects
│   │   │   │   ├── ApiResponse.java
│   │   │   │   ├── UserDto.java
│   │   │   │   ├── CategoryDto.java
│   │   │   │   ├── ItemDto.java
│   │   │   │   └── LogDto.java
│   │   │   └── config/                         # Spring configuration
│   │   │       ├── SecurityConfig.java         # Security & CORS setup
│   │   │       ├── OpenApiConfig.java          # Swagger/OpenAPI setup
│   │   │       └── GlobalExceptionHandler.java # Error handling
│   │   └── resources/
│   │       └── application.properties           # Configuration properties
│   └── test/
│       └── java/com/toolrental/
│           └── ToolRentalApplicationTests.java
├── Dockerfile                                   # Docker image definition
├── pom.xml                                      # Maven dependencies
├── .mvn/                                        # Maven wrapper
└── README.md                                    # This file
```

## Technology Stack

| Component | Version | Purpose |
|-----------|---------|---------|
| Java | 17 | Programming language |
| Spring Boot | 3.1.5 | Framework |
| Spring Data JPA | Latest | ORM and data access |
| Spring Security | Latest | Authentication |
| Hibernate | Latest | JPA implementation |
| MySQL Connector | 8.0.33 | Database driver |
| SpringDoc OpenAPI | 2.2.0 | Swagger/OpenAPI documentation |
| Jakarta Validation | Latest | Bean validation |
| Maven | 3.x | Build tool |

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- MySQL 8.0 running on localhost:3306
- Database `asset_sphere` created

### Installation

1. **Clone the repository**
   ```bash
   cd /path/to/AssetSphere_azure/backend
   ```

2. **Build the project**
   ```bash
   mvn clean package -DskipTests
   ```

3. **Run locally**
   ```bash
   java -jar target/tool-rental-0.0.1-SNAPSHOT.jar
   ```

   Or using Maven:
   ```bash
   mvn spring-boot:run
   ```

The API will be available at `http://localhost:8080`

### Configuration

Set environment variables for database connection:

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/asset_sphere
export SPRING_DATASOURCE_USERNAME=tooluser
export SPRING_DATASOURCE_PASSWORD=toolpassword
export SPRING_JPA_HIBERNATE_DDL_AUTO=update
export SERVER_PORT=8080
```

Or create `application-local.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/asset_sphere
spring.datasource.username=tooluser
spring.datasource.password=toolpassword
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
server.port=8080
```

## API Endpoints

### Health Check
```
GET /api/health
```
Returns application status

**Response:**
```json
{
  "success": true,
  "message": "Application is running",
  "data": "OK",
  "timestamp": "2025-11-03T10:30:00"
}
```

### Authentication

#### Login
```
POST /api/auth/login
```

**Request:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response (Success):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "userId": 1,
    "username": "admin",
    "email": "admin@assetsphere.local",
    "userType": "ADMIN",
    "active": 1
  }
}
```

### Users Management

#### List Users (Paginated)
```
GET /api/users?page=0&size=10&sort=username,asc
```

#### Get User by ID
```
GET /api/users/{id}
```

#### Create User (Admin only)
```
POST /api/users
```

**Request:**
```json
{
  "username": "newuser",
  "email": "newuser@example.com",
  "password": "password123",
  "userType": "EDITOR",
  "active": 1
}
```

#### Update User (Admin only)
```
PUT /api/users/{id}
```

#### Delete User (Admin only)
```
DELETE /api/users/{id}
```

#### Change Password
```
POST /api/users/{id}/change-password
```

**Request:**
```json
{
  "oldPassword": "currentpassword",
  "newPassword": "newpassword123"
}
```

### Categories Management

#### List Categories
```
GET /api/categories?page=0&size=10
```

#### Get Categories List (For Dropdowns)
```
GET /api/categories/list
```

#### Search Categories
```
GET /api/categories/search?search=tools&page=0&size=10
```

#### Get Category by ID
```
GET /api/categories/{id}
```

#### Create Category
```
POST /api/categories
```

**Request:**
```json
{
  "name": "Power Tools",
  "description": "Electric and battery-powered tools"
}
```

#### Update Category
```
PUT /api/categories/{id}
```

#### Delete Category
```
DELETE /api/categories/{id}
```

### Items Management

#### List Items
```
GET /api/items?page=0&size=10
```

#### Get Items in Stock
```
GET /api/items/in-stock?page=0&size=10
```

#### Get Items by Category
```
GET /api/items/by-category/{categoryId}?page=0&size=10&inStockOnly=false
```

#### Search Items
```
GET /api/items/search?search=drill&categoryId=1&page=0&size=10
```

#### Get Item by ID
```
GET /api/items/{id}
```

#### Create Item
```
POST /api/items
```

**Request:**
```json
{
  "name": "DeWalt 20V Drill",
  "categoryId": 1,
  "description": "Professional cordless drill",
  "price": 25.99,
  "stockQuantity": 5
}
```

#### Update Item
```
PUT /api/items/{id}
```

#### Delete Item
```
DELETE /api/items/{id}
```

#### Decrease Stock
```
POST /api/items/{id}/stock/decrease?quantity=1
```

#### Increase Stock
```
POST /api/items/{id}/stock/increase?quantity=5
```

### Logs Management

#### List Logs
```
GET /api/logs?page=0&size=10&action=CREATE&entityType=ITEM
```

#### Get Log by ID
```
GET /api/logs/{id}
```

#### Get Logs for Entity
```
GET /api/logs/by-entity/{entityType}/{entityId}?page=0&size=10
```

#### Log Statistics
```
GET /api/logs/statistics
```

## API Documentation

### Swagger UI
Interactive API documentation available at:
```
http://localhost:8080/swagger-ui/index.html
```

### OpenAPI Specification
JSON specification available at:
```
http://localhost:8080/v3/api-docs
```

## Response Format

All API responses follow a consistent format:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": {},
  "timestamp": "2025-11-03T10:30:00"
}
```

**Fields:**
- `success` - boolean: whether the operation was successful
- `message` - string: human-readable message
- `data` - object: actual response data (null if error)
- `timestamp` - string: ISO 8601 timestamp

### Error Response

```json
{
  "success": false,
  "message": "Resource not found",
  "data": null,
  "timestamp": "2025-11-03T10:30:00"
}
```

**HTTP Status Codes:**
- `200 OK` - Successful GET, PUT
- `201 Created` - Successful POST
- `204 No Content` - Successful DELETE
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Authentication required
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `409 Conflict` - Duplicate entry/constraint violation
- `500 Internal Server Error` - Server error

## Database Schema

### users Table
```sql
CREATE TABLE users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(255) NOT NULL UNIQUE,
  email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  user_type ENUM('admin', 'editor') DEFAULT 'editor',
  active INT DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_username (username),
  INDEX idx_email (email)
);
```

### categories Table
```sql
CREATE TABLE categories (
  category_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL UNIQUE,
  description TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_name (name)
);
```

### items Table
```sql
CREATE TABLE items (
  item_id INT AUTO_INCREMENT PRIMARY KEY,
  category_id INT NOT NULL,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  price DECIMAL(10,2) NOT NULL,
  stock_quantity INT DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (category_id) REFERENCES categories(category_id),
  INDEX idx_category_id (category_id),
  INDEX idx_name (name)
);
```

### logs Table
```sql
CREATE TABLE logs (
  log_id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT,
  action VARCHAR(255) NOT NULL,
  entity_type VARCHAR(255) NOT NULL,
  entity_id INT,
  old_value JSON,
  new_value JSON,
  ip_address VARCHAR(45),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  INDEX idx_user_id (user_id),
  INDEX idx_action (action),
  INDEX idx_entity_type (entity_type),
  INDEX idx_created_at (created_at)
);
```

## Default Test Data

### Users
- **Admin:** username=`admin`, password=`admin123`
- **Editor:** username=`editor`, password=`editor123`

### Categories
- Power Tools
- Hand Tools
- Safety Equipment
- Testing Equipment
- Accessories

### Items
Sample items are provided in each category with stock quantities and pricing.

## Architecture

### Layered Architecture

```
┌─────────────────────────────────────┐
│      REST Controllers               │ HTTP Layer
│  - Handle HTTP requests/responses   │
├─────────────────────────────────────┤
│      Services                       │ Business Logic Layer
│  - Implement business logic         │
│  - Data validation                  │
│  - Transactions                     │
├─────────────────────────────────────┤
│      Repositories                   │ Data Access Layer
│  - Database queries via JPA         │
│  - Spring Data repositories         │
├─────────────────────────────────────┤
│      JPA Entities                   │ ORM Layer
│  - Map database tables              │
│  - Hibernate ORM                    │
├─────────────────────────────────────┤
│      MySQL Database                 │ Data Storage
│  - Persistent data storage          │
└─────────────────────────────────────┘
```

## Key Design Patterns

1. **Repository Pattern** - Data access abstraction via Spring Data JPA
2. **Service Layer** - Business logic separation from controllers
3. **DTO Pattern** - Data transfer objects for API responses
4. **Global Exception Handling** - Centralized error handling
5. **Pagination** - Efficient data fetching for large datasets
6. **Input Validation** - Jakarta Validation annotations
7. **Password Security** - BCrypt hashing for passwords

## Development

### Running Tests
```bash
mvn test
```

### Building Docker Image
```bash
docker build -t assetsphere-api .
```

### Running with Docker
```bash
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/asset_sphere \
  -e SPRING_DATASOURCE_USERNAME=tooluser \
  -e SPRING_DATASOURCE_PASSWORD=toolpassword \
  assetsphere-api
```

## Troubleshooting

### Database Connection Issues
- Verify MySQL is running on `localhost:3306`
- Check credentials in environment variables
- Ensure database `asset_sphere` exists

### Port Already in Use
- Change `server.port` in properties (default: 8080)
- Or kill process using port: `lsof -ti:8080 | xargs kill -9`

### Compilation Errors
- Ensure Java 17 is installed: `java -version`
- Run `mvn clean install` to refresh dependencies
- Check pom.xml for missing dependencies

## Contributing

When adding new features:
1. Add entity class in `entity/` folder
2. Create repository in `repository/` folder
3. Create service in `service/` folder
4. Create controller in `controller/` folder
5. Create DTOs in `dto/` folder
6. Add comprehensive JavaDoc comments
7. Update this README with new endpoints
8. Test all endpoints with Swagger UI

## License

MIT License

## Support

For issues or questions:
1. Check this README
2. Review inline code comments
3. Check Swagger documentation at `/swagger-ui/index.html`
4. Review implementation guide in project root: `IMPLEMENTATION_GUIDE.md`

---

**Last Updated:** 2025-11-03
**Version:** 1.0 - Simple Skeleton
