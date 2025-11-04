# AssetSphere - Documentation

Quick links to project documentation.

## 📚 Core Documentation
- **[../README.md](../README.md)** - Project overview & quick start
- **[../backend/README.md](../backend/README.md)** - Backend architecture & development
- **[../admin-frontend/README.md](../admin-frontend/README.md)** - Admin dashboard features
- **[../customer-frontend/README.md](../customer-frontend/README.md)** - Customer interface features

## 📖 Guides
- **[DEVELOPMENT_SETUP.md](DEVELOPMENT_SETUP.md)** - Get development environment running
- **[API_INTEGRATION.md](API_INTEGRATION.md)** - Using the API (with code examples)
- **[INDEX.md](INDEX.md)** - Complete documentation map

## 🎯 Quick Start

### Using Docker Compose (Recommended)
```bash
# Start all services
docker-compose up -d

# Verify services are running
docker-compose ps
```

### Access Services
| Service | URL | Purpose |
|---------|-----|---------|
| Customer Frontend | http://localhost:3000 | Public inventory browsing |
| Admin Dashboard | http://localhost:3001 | ERP interface (requires login) |
| REST API | http://localhost:8080 | API endpoint |
| Swagger UI | http://localhost:8080/swagger-ui/ | Interactive API documentation |
| Database Admin | http://localhost:8081 | Adminer (database UI) |

## 🔐 Default Credentials

**Admin User** (Full Access):
- Username: `admin`
- Password: `admin123`

**Editor User** (Limited - Create but not Delete):
- Username: `editor` (create via API)
- Password: `Editor123456`

## 🏗️ Project Overview

### Architecture
AssetSphere follows a **3-tier layered architecture**:

```
┌─────────────────────────────────────┐
│     React Frontends                 │  Presentation Layer
│  (Customer + Admin)                 │
├─────────────────────────────────────┤
│     REST API (Spring Boot)          │  API Layer
│  Controllers → Services             │
├─────────────────────────────────────┤
│     Business Logic & Repositories   │  Logic Layer
│  Spring Data JPA                    │
├─────────────────────────────────────┤
│     MySQL Database                  │  Data Layer
└─────────────────────────────────────┘
```

### Technology Stack

**Backend:**
- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- MySQL 8.0
- Maven

**Frontend:**
- React 19 with TypeScript
- Vite build tool
- Material-UI 5 (Admin only)
- React Router v6 (Admin only)

**DevOps:**
- Docker
- Docker Compose
- Adminer (database UI)

### Key Features

**Core Functionality:**
- User management with role-based access
- Category management for inventory organization
- Complete item/inventory CRUD operations
- Stock tracking and management
- Search and filtering capabilities

**Security:**
- BCrypt password hashing
- Role-based access control (ADMIN/EDITOR)
- Protected routes and endpoints
- Authorization checks on sensitive operations

**User Experience:**
- Clean, intuitive interfaces
- Responsive design for all devices
- Loading states and error messages
- Pagination for large datasets

## 📊 Database Schema

Three main tables with automatic creation via Hibernate:

### users
- userId (PK, auto-increment)
- username (unique)
- email (unique)
- passwordHash (BCrypt hashed)
- userType (ADMIN or EDITOR)
- active (soft delete flag)
- createdAt, updatedAt

### categories
- categoryId (PK, auto-increment)
- name (unique)
- description
- createdAt, updatedAt

### items
- itemId (PK, auto-increment)
- categoryId (FK to categories)
- name
- description
- price (decimal)
- stockQuantity
- createdAt, updatedAt

## 🚀 Getting Started

### Prerequisites
- Docker & Docker Compose (recommended)
- OR: Java 17+, Node.js 18+, MySQL 8.0

### Step-by-Step Setup

1. **Clone/Navigate to project:**
   ```bash
   cd javaReactSkeleton
   ```

2. **Start services:**
   ```bash
   docker-compose up -d
   ```

3. **Verify services:**
   ```bash
   docker-compose ps
   ```

4. **Access admin dashboard:**
   - Go to http://localhost:3001
   - Login with admin / admin123

5. **Explore API:**
   - Visit http://localhost:8080/swagger-ui/

## 🧪 Testing & Verification

### Test Customer Frontend
- Browse to http://localhost:3000
- Search items
- Filter by categories
- View item details

### Test Admin Dashboard
- Login at http://localhost:3001
- Create/edit/delete items, categories, users
- Verify delete button only appears for ADMIN user
- Check statistics on dashboard

### Test API with Swagger
- Access http://localhost:8080/swagger-ui/
- Try endpoints for each resource
- Monitor DELETE endpoint authorization

## 🐛 Troubleshooting

### Services Not Starting
```bash
# Check logs
docker-compose logs

# Restart all services
docker-compose restart

# Full restart (cleans volumes)
docker-compose down
docker-compose up -d
```

### Database Issues
```bash
# Access database
docker-compose exec mysql mysql -u tooluser -p assetsphere

# Or use Adminer at http://localhost:8081
# Server: mysql, Username: tooluser, Password: toolpassword
```

### Frontend Not Loading
- Check http://localhost:8080/swagger-ui/ (should load if API is running)
- Verify environment variables: `VITE_API_BASE_URL=http://localhost:8080`
- Check browser console for errors

### Login Fails
- Verify admin user exists: `SELECT * FROM users;`
- Check password hash is correct
- Ensure email/password fields are correct

See individual component READMEs for detailed troubleshooting.

## 📖 Documentation Sections

### For Backend Developers
Start with **[../backend/README.md](../backend/README.md)** for:
- Complete API endpoint documentation
- Database schema and relationships
- Configuration and security settings
- Spring Boot best practices

### For Frontend Developers
Check **[../admin-frontend/README.md](../admin-frontend/README.md)** and **[../customer-frontend/README.md](../customer-frontend/README.md)** for:
- Component structure and styling
- State management and routing
- API integration patterns
- Authentication and authorization

### For DevOps/Infrastructure
Review main **[../README.md](../README.md)** and Docker configuration for:
- Docker Compose setup
- Environment variables
- Database initialization
- Deployment considerations

## ✨ Features by Component

### Customer Frontend (localhost:3000)
✅ Browse inventory items
✅ Search by name/description
✅ Filter by category
✅ View item details
✅ Pagination
✅ No authentication required
✅ Responsive design

### Admin Frontend (localhost:3001)
✅ Secure login
✅ Dashboard with statistics
✅ Items CRUD
✅ Categories CRUD
✅ Users management
✅ Role-based access (ADMIN/EDITOR)
✅ Delete operations (ADMIN only)
✅ Full-width responsive design

### REST API (localhost:8080)
✅ User authentication
✅ User management
✅ Category CRUD
✅ Item CRUD
✅ Stock management
✅ Search and filtering
✅ Pagination
✅ Swagger/OpenAPI documentation

## 🔄 Workflow Examples

### Creating a New Item
1. Login to admin dashboard (http://localhost:3001)
2. Navigate to Items → Create New
3. Fill in details and select category
4. Click Save
5. Item appears in both admin dashboard and customer frontend

### Managing Users
1. Login as ADMIN user
2. Navigate to Users section
3. Create/edit/delete users as needed
4. Assign ADMIN or EDITOR role
5. Editor users can create items but cannot delete

### Viewing Inventory
**As Customer:**
- Visit http://localhost:3000
- Browse items
- Search and filter

**As Admin:**
- Login to http://localhost:3001
- View all items with full details
- Manage stock quantities

## 📞 Support & Resources

### Quick Links
- **Main README:** [../README.md](../README.md)
- **API Docs:** http://localhost:8080/swagger-ui/
- **Adminer DB:** http://localhost:8081

### Component Links
- **Backend:** [../backend/README.md](../backend/README.md)
- **Admin Frontend:** [../admin-frontend/README.md](../admin-frontend/README.md)
- **Customer Frontend:** [../customer-frontend/README.md](../customer-frontend/README.md)

### Common Issues
1. **Port conflicts** - Kill existing processes or change ports in docker-compose.yml
2. **Database errors** - Check logs: `docker-compose logs mysql`
3. **API not responding** - Restart backend: `docker-compose restart backend`
4. **Frontend can't connect to API** - Verify VITE_API_BASE_URL in .env

## 🎓 Learning Paths

### Learn Full Stack
1. Read main [../README.md](../README.md) for overview
2. Explore [../backend/README.md](../backend/README.md) for API design
3. Study [../admin-frontend/README.md](../admin-frontend/README.md) for React patterns
4. Review [../customer-frontend/README.md](../customer-frontend/README.md) for alternate approach

### Learn Backend Only
Focus on [../backend/README.md](../backend/README.md):
- Spring Boot structure
- JPA/Hibernate usage
- Service layer patterns
- REST API design

### Learn Frontend Only
Check both frontend READMEs:
- React component patterns
- State management
- API integration
- Styling approaches

## 📈 Performance Tips

- Database has indexes on frequently queried columns
- Pagination prevents loading large datasets
- Lazy loading for relationships
- Caching can be added for categories list

## 🔒 Security Notes

- Passwords are BCrypt hashed
- Soft deletes preserve data history
- SQL injection prevented via JPA parameterized queries
- CORS enabled for development
- Role checks on sensitive operations

---

**Last Updated:** 2024
**Project:** AssetSphere Inventory Management System
**Version:** 1.0
