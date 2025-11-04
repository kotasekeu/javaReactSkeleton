# AssetSphere - Inventory Management System

A comprehensive, full-stack asset and inventory management system built with Spring Boot, React, and MySQL. This project provides a complete ERP solution with separate REST API backend, customer-facing inventory browsing frontend, and admin dashboard for inventory management.

## 🎯 Project Overview

AssetSphere is a production-ready application that demonstrates best practices for:
- **Backend**: Spring Boot REST API with layered architecture
- **Admin Interface**: React-based ERP dashboard with authentication and CRUD operations
- **Customer Interface**: Public-facing inventory browsing and search
- **Database**: MySQL with automatic schema initialization
- **Containerization**: Docker Compose for multi-container orchestration


## 📋 Features

### Core Functionality
- **User Management** - Authentication, user CRUD, password management
- **Category Management** - Create, read, update, delete item categories
- **Inventory Management** - Full CRUD for inventory items with stock tracking
- **Filtering & Search** - Search items by name, filter by category
- **Audit Logging** - Track all user actions and system changes
- **Role-Based Access** - Admin (full access) and Editor (limited access) roles

### API Features
- RESTful endpoints for all operations
- Pagination support for large datasets
- Global exception handling
- Input validation with detailed error messages
- CORS support for multi-origin requests
- Swagger/OpenAPI documentation
- Consistent JSON response format

### Security
- BCrypt password hashing
- Role-based access control
- CORS configuration for trusted origins
- SQL injection prevention via parameterized queries
- Input validation and sanitization

## 📁 Project Structure

```
javaReactSkeleton/
├── backend/                          # Spring Boot 3.1.5 REST API
│   ├── src/
│   │   ├── main/java/com/toolrental/
│   │   │   ├── entity/              # JPA entities (User, Category, Item)
│   │   │   ├── repository/          # Data access layer (Spring Data JPA)
│   │   │   ├── service/             # Business logic layer
│   │   │   ├── controller/          # REST endpoints
│   │   │   ├── dto/                 # Data transfer objects
│   │   │   ├── config/              # Security, exception handling, OpenAPI
│   │   │   └── exception/           # Custom exceptions
│   │   └── resources/
│   │       └── application.properties
│   ├── Dockerfile
│   ├── pom.xml
│   └── README.md                    # Backend documentation
│
├── customer-frontend/                # Customer React UI (Port 3000)
│   ├── src/
│   │   ├── App.tsx                 # Main component with routing
│   │   ├── App.css                 # Responsive styling
│   │   ├── main.tsx                # Entry point
│   │   └── index.css               # Base styles
│   ├── Dockerfile
│   ├── package.json
│   ├── vite.config.ts
│   └── README.md                    # Customer frontend documentation
│
├── admin-frontend/                   # Admin React UI (Port 3001)
│   ├── src/
│   │   ├── App.tsx                 # Router with protected routes
│   │   ├── AuthContext.tsx         # Authentication context
│   │   ├── pages/                  # Page components
│   │   │   ├── Login.tsx
│   │   │   ├── Dashboard.tsx
│   │   │   ├── Items.tsx, ItemEdit.tsx, ItemDetail.tsx
│   │   │   ├── Categories.tsx, CategoryEdit.tsx, CategoryDetail.tsx
│   │   │   └── Users.tsx, UserEdit.tsx, UserDetail.tsx
│   │   ├── main.tsx                # Entry point
│   │   └── App.css                 # Global styles
│   ├── Dockerfile
│   ├── package.json
│   ├── vite.config.ts
│   └── README.md                    # Admin frontend documentation
│
├── mysql-init/                       # Database initialization
│   ├── 01-init.sql                 # Sample data (Hibernate creates tables)
│   └── README.md
│
├── docs/                             # Project documentation
│   └── README.md                    # Project overview & quick start
│
├── docker-compose.yml                # Multi-container orchestration
├── .env                              # Environment variables
└── README.md                         # This file
```

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose
- OR: Java 17, Node.js 18+, MySQL 8.0

### Option 1: Docker Compose (Recommended)

```bash
# Navigate to project
cd /path/to/AssetSphere_azure

# Start all services
docker-compose up -d

# Verify services
docker-compose ps
```

Services available at:
- **Customer Frontend:** http://localhost:3000 (Public inventory browsing)
- **Admin Dashboard:** http://localhost:3001 (ERP interface)
- **REST API:** http://localhost:8080
- **API Documentation:** http://localhost:8080/swagger-ui/
- **Database Admin:** http://localhost:8081 (Adminer)

### Option 2: Local Development

```bash
# Backend
cd backend
mvn clean package -DskipTests
mvn spring-boot:run

# Customer Frontend (new terminal)
cd customer-frontend
npm install
npm run dev

# Admin Frontend (new terminal)
cd admin-frontend
npm install
npm run dev
```

## 🔐 Default Credentials

**Admin User** (Full Access):
```
Username: admin
Password: admin123
```

**Editor User** (Limited Access - can create but not delete):
```
Username: editor
Password: Editor123456
```

Create editor user via API:
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username":"editor",
    "email":"editor@assetsphere.local",
    "passwordHash":"Editor123456",
    "userType":"EDITOR"
  }'
```

## 📚 API Documentation

### Access Interactive Swagger UI
```
http://localhost:8080/swagger-ui/
```

### Core Endpoints

**Authentication:**
| Endpoint | Method | Purpose |
|----------|--------|---------|
| `/api/auth/login` | POST | User login |
| `/api/auth/logout` | POST | User logout |

**Users:**
| Endpoint | Method | Purpose | Auth |
|----------|--------|---------|------|
| `/api/users` | GET | List users | None* |
| `/api/users` | POST | Create user | ADMIN |
| `/api/users/:id` | GET | Get user | None* |
| `/api/users/:id` | PUT | Update user | ADMIN |
| `/api/users/:id` | DELETE | Delete user | ADMIN |

**Categories:**
| Endpoint | Method | Purpose | Auth |
|----------|--------|---------|------|
| `/api/categories` | GET | List categories | None* |
| `/api/categories/list` | GET | Categories (dropdown) | None* |
| `/api/categories/:id` | GET | Get category | None* |
| `/api/categories` | POST | Create category | EDITOR+ |
| `/api/categories/:id` | PUT | Update category | EDITOR+ |
| `/api/categories/:id` | DELETE | Delete category | ADMIN |

**Items:**
| Endpoint | Method | Purpose | Auth |
|----------|--------|---------|------|
| `/api/items` | GET | List items | None* |
| `/api/items/search` | GET | Search items | None* |
| `/api/items/by-category/:id` | GET | Filter by category | None* |
| `/api/items/:id` | GET | Get item | None* |
| `/api/items` | POST | Create item | EDITOR+ |
| `/api/items/:id` | PUT | Update item | EDITOR+ |
| `/api/items/:id` | DELETE | Delete item | ADMIN |
| `/api/items/:id/stock/increase` | POST | Add stock | - |
| `/api/items/:id/stock/decrease` | POST | Remove stock | - |

*Currently allowing all requests (role checks in controllers)

See [backend/README.md](backend/README.md) for complete endpoint documentation.

## 🏗️ Architecture

### Layered Architecture

```
┌──────────────────────┐
│   React Frontends    │ Presentation Layer
│ (Customer + Admin)   │
├──────────────────────┤
│   REST API Gateway   │ HTTP Layer
├──────────────────────┤
│   Spring Boot        │ Business Logic
│ (Controllers →       │
│  Services →          │
│  Repositories)       │
├──────────────────────┤
│  MySQL Database      │ Data Storage
└──────────────────────┘
```

### Database Schema (3 Tables)

**users** → User accounts with authentication
- Fields: userId, username, email, passwordHash, userType (ADMIN/EDITOR), active, createdAt, updatedAt
- Constraints: Unique username and email

**categories** → Item category definitions
- Fields: categoryId, name, description, createdAt, updatedAt
- Constraints: Unique category name

**items** → Inventory items with stock tracking
- Fields: itemId, categoryId (FK), name, description, price, stockQuantity, createdAt, updatedAt
- Constraints: Foreign key to categories, positive price

## 🛠️ Technology Stack

### Backend
- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- MySQL 8.0
- Maven

### Frontend
- React 19 with TypeScript
- Vite (modern build tool)
- Material-UI 5 (Admin Dashboard only)
- Fetch API (no axios)
- React Router v6 (Admin only)

### DevOps
- Docker
- Docker Compose
- MySQL
- Adminer (Database UI)

## 📖 Documentation

### Complete Documentation Set
- **[docs/README.md](docs/README.md)** - Project overview, quick start, and architecture
- **[backend/README.md](backend/README.md)** - REST API endpoints, configuration, and development guide
- **[admin-frontend/README.md](admin-frontend/README.md)** - ERP dashboard features, pages, and authentication
- **[customer-frontend/README.md](customer-frontend/README.md)** - Public inventory interface and search functionality

### Documentation Highlights
- Complete API endpoint reference with examples
- Role-based access control documentation
- Database schema and relationships
- Frontend authentication and routing
- Troubleshooting guides for all components
- Development and deployment instructions

## 🔧 Configuration

### Environment Variables (.env)

```env
# MySQL Database
MYSQL_ROOT_PASSWORD=root
MYSQL_DATABASE=assetsphere
MYSQL_USER=tooluser
MYSQL_PASSWORD=toolpassword

# Backend (Spring Boot)
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/assetsphere
SPRING_DATASOURCE_USERNAME=tooluser
SPRING_DATASOURCE_PASSWORD=toolpassword
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.MySQL8Dialect
SERVER_PORT=8080

# Frontend (Vite)
VITE_API_BASE_URL=http://localhost:8080
```

### Database Initialization
- Tables are automatically created by Hibernate from JPA entities
- Sample data is inserted from `mysql-init/01-init.sql`
- Includes: 1 admin user, 5 categories, 5 sample items
- Data persists in `mysql-data/` volume across restarts

## 📊 Database Verification

```bash
# Connect to database via Docker
docker-compose exec mysql mysql -u tooluser -p assetsphere

# Or via Adminer
# http://localhost:8081
# Server: mysql
# Username: tooluser
# Password: toolpassword
# Database: assetsphere

# Verify tables exist
SHOW TABLES;

# Check sample data
SELECT * FROM users;
SELECT * FROM categories;
SELECT COUNT(*) FROM items;
```

## 🧪 Testing

### Using Swagger UI
```
http://localhost:8080/swagger-ui/
```

### Frontend Testing
**Customer Frontend (localhost:3000):**
- [ ] Browse inventory items
- [ ] Search items by name
- [ ] Filter by categories
- [ ] View item details
- [ ] Pagination works correctly

**Admin Frontend (localhost:3001):**
- [ ] Login with admin credentials
- [ ] Dashboard shows correct statistics
- [ ] Items CRUD (create, read, update, delete)
- [ ] Categories CRUD
- [ ] Users management
- [ ] Delete buttons appear for ADMIN only
- [ ] Logout functionality

### API Testing Checklist
- [ ] POST /api/auth/login - User login
- [ ] GET /api/items - List items
- [ ] GET /api/items/:id - Get item detail
- [ ] POST /api/items - Create item (requires ADMIN/EDITOR)
- [ ] PUT /api/items/:id - Update item
- [ ] DELETE /api/items/:id - Delete item (ADMIN only, requires X-User-Type header)
- [ ] GET /api/categories - List categories
- [ ] POST /api/categories - Create category
- [ ] GET /api/users - List users
- [ ] POST /api/users - Create user (ADMIN only)
- [ ] DELETE /api/users/:id - Delete user (ADMIN only)

## 🐛 Troubleshooting

### Port Already in Use
```bash
# Find and kill process using port 8080
lsof -ti:8080 | xargs kill -9

# Or for other ports (3000, 3001, 3306)
lsof -ti:3000 | xargs kill -9
```

### Database Connection Error
```bash
docker-compose logs mysql
docker-compose ps

# Restart MySQL
docker-compose restart mysql
```

### Backend Not Responding
```bash
docker-compose logs backend

# Check if tables were created
docker-compose exec mysql mysql -u tooluser -p assetsphere -e "SHOW TABLES;"
```

### Frontend Not Loading
```bash
# Check frontend logs
docker-compose logs customer-frontend
docker-compose logs admin-frontend

# Verify API connectivity
curl http://localhost:8080/swagger-ui/
```

### Login Not Working
- Verify credentials: admin / admin123
- Check backend logs for errors
- Verify database has users table with admin user
- Check that password is being sent as "password" field (not "passwordHash")

### Delete Operations Fail (403 Forbidden)
- Ensure you're logged in as ADMIN user
- Check that X-User-Type header is being sent with DELETE requests
- Verify user role in database: `SELECT * FROM users WHERE username='admin';`

### CORS Errors
- Check SecurityConfig.java allows your frontend origin
- Verify VITE_API_BASE_URL points to http://localhost:8080
- Browser console shows specific CORS error details

### Items/Categories Not Displaying
- Verify database has data: `SELECT COUNT(*) FROM items;`
- Check API response: `curl http://localhost:8080/api/items`
- Check browser network tab for failed requests
- Verify Hibernate created tables correctly

## 📦 Docker Commands

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Rebuild images
docker-compose up -d --build

# Access MySQL CLI
docker-compose exec mysql mysql -u tooluser -p asset_sphere
```

## 🚢 Deployment

### Production Considerations
- Update .env with production URLs
- Use strong database passwords
- Enable SSL/TLS on API
- Configure firewall rules
- Set up database backups
- Monitor logs and performance

## 📈 Performance

- Database indexes on frequently queried columns
- Pagination for large datasets
- Lazy loading of relationships
- Connection pooling
- Caching (if needed)

## 🤝 Contributing

To add new features:

1. Create entity in `backend/src/main/java/com/toolrental/entity/`
2. Create repository
3. Create service with business logic
4. Create controller with REST endpoints
5. Create DTOs for API responses
6. Add JavaDoc comments
7. Test via Swagger UI
8. Update documentation

## 📄 License

MIT License

## 📞 Support

1. **Check Documentation:**
   - IMPLEMENTATION_GUIDE.md
   - backend/README.md
   - mysql-init/README.md

2. **Review Code Comments:**
   - JavaDoc in entity classes
   - Comments in service methods
   - Comments in controller endpoints

3. **Use Swagger UI:**
   - http://localhost:8080/swagger-ui/index.html

4. **Check Logs:**
   - `docker-compose logs backend`
   - `docker-compose logs mysql`
   - Browser console for frontend errors

## 📱 Application Interfaces

### Customer Frontend (localhost:3000)
- Public inventory browsing interface
- No authentication required
- Search items by name/description
- Filter by categories
- View item details
- Pagination (2 items per page)
- Responsive design

### Admin Frontend (localhost:3001)
- Secure login interface (admin / admin123)
- Dashboard with statistics
- Items management (CRUD)
- Categories management (CRUD)
- Users management (CRUD)
- Role-based access control
- Delete operations restricted to ADMIN users
- Full-width responsive design

### REST API (localhost:8080)
- Complete inventory management API
- User authentication and management
- Category management
- Item inventory management with stock tracking
- Role-based authorization
- Paginated responses
- Swagger/OpenAPI documentation

## 🔄 Data Flow

```
Customer Frontend → REST API → Business Logic → Database
(Browse only)     (Requests)   (Services)      (MySQL)
                      ↓
                 Role Checks
                 (Controllers)
                      ↓
Admin Frontend   (Response)
(Full CRUD)      (JSON)
```

## 🎓 Learning Resources

This project demonstrates:
- Spring Boot 3.1.5 REST API development with clean architecture
- React 19 with TypeScript for type-safe frontend development
- Material-UI 5 for professional dashboard design
- Layered architecture (Controller → Service → Repository)
- JPA/Hibernate for database operations
- Role-based access control (RBAC)
- MySQL database design with relationships
- Docker containerization and Docker Compose orchestration
- Authentication and password hashing with BCrypt
- RESTful API design patterns
- Pagination and search functionality
- Error handling and validation

## ✨ Key Features

**Security:**
- BCrypt password hashing
- Role-based access control (ADMIN vs EDITOR)
- Protected routes in admin frontend
- Authorization checks on sensitive operations

**User Experience:**
- Responsive design across all devices
- Intuitive navigation and UI
- Loading states and error messages
- Search and filtering capabilities
- Pagination for large datasets

**Code Quality:**
- Clean separation of concerns (layered architecture)
- Type safety with TypeScript and Java
- Comprehensive documentation
- Consistent error handling
- Input validation

---

