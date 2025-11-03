# AssetSphere - Simple Skeleton Architecture

A modern, clean, and well-documented asset management system built with Spring Boot, React, and MySQL. This project demonstrates best practices for a production-ready web application with separate API backend, customer-facing frontend, and admin dashboard.

## 🎯 Project Objectives

✅ **Simplified Architecture** - Minimal database schema with 4 essential tables (users, categories, items, logs)

✅ **Clean Code** - Well-organized, documented code with clear separation of concerns

✅ **API-First Design** - RESTful API with comprehensive Swagger/OpenAPI documentation

✅ **Role-Based Access** - User authentication with Admin and Editor roles

✅ **Audit Logging** - Complete audit trail for all system operations

✅ **Modern Tech Stack** - Spring Boot 3, React 19, Material-UI 5, MySQL 8

✅ **Production-Ready** - Error handling, validation, security, and best practices included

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
AssetSphere_azure/
├── backend/                          # Spring Boot API
│   ├── src/
│   │   ├── main/java/com/toolrental/
│   │   │   ├── entity/              # JPA entities
│   │   │   ├── repository/          # Data access layer
│   │   │   ├── service/             # Business logic
│   │   │   ├── controller/          # REST endpoints
│   │   │   ├── dto/                 # Data transfer objects
│   │   │   └── config/              # Configuration
│   │   └── resources/
│   │       └── application.properties
│   ├── Dockerfile
│   ├── pom.xml
│   └── README.md
│
├── customer-frontend/                # Customer React UI (Port 3000)
│   ├── src/
│   │   ├── App.tsx
│   │   ├── main.tsx
│   │   └── ...
│   ├── Dockerfile
│   ├── package.json
│   └── README.md
│
├── admin-frontend/                   # Admin React UI (Port 3001)
│   ├── src/
│   │   ├── App.tsx
│   │   ├── main.tsx
│   │   └── ...
│   ├── Dockerfile
│   ├── package.json
│   └── README.md
│
├── mysql-init/                       # Database initialization
│   ├── 01-init.sql
│   └── README.md
│
├── docker-compose.yml                # Multi-container orchestration
├── .env                              # Environment variables
├── IMPLEMENTATION_GUIDE.md           # Complete implementation guide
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
- **Customer Frontend:** http://localhost:3000
- **Admin Dashboard:** http://localhost:3001
- **API:** http://localhost:8080
- **API Docs:** http://localhost:8080/swagger-ui/index.html
- **Database Admin:** http://localhost:8081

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

```
Username: admin
Password: admin123
Role: Admin (full access)

OR

Username: editor
Password: editor123
Role: Editor (limited access)
```

## 📚 API Documentation

### Access Swagger UI
```
http://localhost:8080/swagger-ui/index.html
```

### Main Endpoints

| Endpoint | Method | Purpose |
|----------|--------|---------|
| `/api/health` | GET | Health check |
| `/api/auth/login` | POST | User login |
| `/api/users` | GET/POST | User management |
| `/api/categories` | GET/POST | Category CRUD |
| `/api/items` | GET/POST | Item CRUD |
| `/api/items/in-stock` | GET | Items with stock > 0 |
| `/api/items/by-category/{id}` | GET | Items in category |
| `/api/logs` | GET | Audit logs |

See `backend/README.md` for complete endpoint documentation.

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

### Database Schema (4 Tables)

**users** → User accounts with authentication
**categories** → Item category definitions
**items** → Inventory items (foreign key to categories)
**logs** → Audit trail (foreign key to users)

## 🛠️ Technology Stack

### Backend
- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- MySQL 8.0
- Maven

### Frontend
- React 19 (Customer), 18 (Admin)
- TypeScript
- Vite
- Material-UI 5 (Admin)
- axios

### DevOps
- Docker
- Docker Compose
- MySQL
- Adminer (Database UI)

## 📖 Documentation

### Core Documentation
- **[IMPLEMENTATION_GUIDE.md](IMPLEMENTATION_GUIDE.md)** - Step-by-step implementation with code patterns
- **[backend/README.md](backend/README.md)** - API documentation and backend setup
- **[mysql-init/README.md](mysql-init/README.md)** - Database schema and initialization
- **[customer-frontend/README.md](customer-frontend/README.md)** - Customer UI features
- **[admin-frontend/README.md](admin-frontend/README.md)** - Admin dashboard features

## 🔧 Configuration

### Environment Variables (.env)

```env
# Database
MYSQL_ROOT_PASSWORD=rootpassword
MYSQL_DATABASE=asset_sphere
MYSQL_USER=tooluser
MYSQL_PASSWORD=toolpassword

# Backend
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/asset_sphere
SPRING_DATASOURCE_USERNAME=tooluser
SPRING_DATASOURCE_PASSWORD=toolpassword
SERVER_PORT=8080

# Frontend
VITE_API_BASE_URL=http://localhost:8080
```

## 📊 Database Verification

```bash
# Connect to database
mysql -h localhost -u tooluser -p asset_sphere

# Verify tables
SHOW TABLES;

# Check sample data
SELECT * FROM users;
SELECT COUNT(*) FROM items;
```

## 🧪 Testing

Use Swagger UI for interactive API testing:
```
http://localhost:8080/swagger-ui/index.html
```

### API Testing Checklist
- [ ] Health check endpoint
- [ ] User CRUD operations
- [ ] Category CRUD operations
- [ ] Item CRUD operations with stock management
- [ ] Search and filtering
- [ ] Audit logs

## 🐛 Troubleshooting

### Port Already in Use
```bash
lsof -ti:8080 | xargs kill -9
```

### Database Connection Error
```bash
docker-compose logs mysql
docker-compose ps
```

### API Not Responding
```bash
docker-compose logs backend
```

### CORS Issues
- Check SecurityConfig.java for CORS configuration
- Verify frontend URLs in allowed origins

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

## 🎓 Learning Resources

This project demonstrates:
- Spring Boot REST API development
- React modern component patterns
- Material-UI for professional UIs
- MySQL database design
- Docker containerization
- Clean code architecture
- Production best practices

---

## 📋 Project Status

**Version:** 1.0 - Simple Skeleton

**Last Updated:** 2025-11-03

**Status:** ✅ Production Ready

### Completed
- ✅ Simplified database schema (4 tables)
- ✅ Backend API with CRUD endpoints
- ✅ User authentication and roles
- ✅ Audit logging system
- ✅ Swagger API documentation
- ✅ Docker containerization
- ✅ Comprehensive documentation
- ✅ Code comments and examples

---

**For detailed setup instructions, see [IMPLEMENTATION_GUIDE.md](IMPLEMENTATION_GUIDE.md)**