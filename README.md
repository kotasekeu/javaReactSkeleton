# AssetSphere - Inventory Management System

Full-stack app: Spring Boot (8080) + React Admin (3001) + React Customer (3000) + MySQL.

**Clone, run `docker-compose up -d`, done.**

Login to admin: `http://localhost:3001` → admin / admin123

## Services

| Service | URL | Purpose |
|---------|-----|---------|
| Customer Frontend | http://localhost:3000 | Browse items (no login) |
| Admin Dashboard | http://localhost:3001 | Manage inventory (login required) |
| REST API | http://localhost:8080 | Backend endpoints |
| API Docs | http://localhost:8080/swagger-ui/ | All endpoints + test them |
| Database UI | http://localhost:8081 | Browse/edit database (optional) |

## Setup (First Time)

```bash
docker-compose up -d
docker-compose ps        # Verify all running
```

All services start automatically. Takes 30 seconds for MySQL to initialize.

**If something breaks:** `docker-compose down` then `docker-compose up -d`

## What's Inside

```
backend/                 ← Java Spring Boot API
├── entity/             ← Database schemas (User, Item, Category)
├── controller/         ← API endpoints
├── service/            ← Business logic
├── dto/                ← API response format
├── config/             ← Security settings
└── pom.xml             ← Java dependencies

admin-frontend/         ← React dashboard
├── pages/              ← Dashboard, Items, Users, Categories
├── AuthContext.tsx     ← Login/logout
└── App.css             ← Styling

customer-frontend/      ← React public browsing
├── App.tsx             ← Everything in one file
└── App.css             ← Styling

docker-compose.yml      ← Defines all services
.env                    ← Database credentials
```

## Where to Change Things

### Add New Database Column (e.g., phone to User)
1. Edit: `backend/src/main/java/com/toolrental/entity/User.java`
   - Add: `private String phone;`
2. Edit: `backend/src/main/java/com/toolrental/dto/UserDto.java`
   - Add: `private String phone;`
3. Restart backend: `docker-compose restart backend`
4. Database updates automatically

### Create New API Endpoint (e.g., GET /api/items/expensive)
1. Edit: `backend/src/main/java/com/toolrental/controller/ItemController.java`
   - Add method with `@GetMapping("/expensive")`
2. Restart: `docker-compose restart backend`
3. Test at: http://localhost:8080/swagger-ui/

### Change Admin Dashboard Design
1. Edit: `admin-frontend/src/App.css`
2. Or edit components in `admin-frontend/src/pages/*.tsx`
3. Changes reload automatically (if running locally) or restart container

### Change Customer Frontend
1. Edit: `customer-frontend/src/App.tsx` or `App.css`
2. Restart: `docker-compose restart customer-frontend`

### Add Validation / Check User is Admin
Backend only:
1. Edit: `backend/src/main/java/com/toolrental/service/ItemService.java`
2. Add check like: `if (!"ADMIN".equals(userType)) throw exception`
3. Restart backend

Frontend (React):
1. Check logged-in user: `const { user } = useAuth()`
2. Check role: `if (user.userType === 'ADMIN') { ... }`
3. See `/admin-frontend/src/pages/Items.tsx` for example

## Special Files

### `mvnw` (Backend)
Java build tool. Like npm but for Java. Used in Docker automatically.

### `pom.xml` (Backend)
List of Java libraries. Edit to add new dependencies.
```bash
./mvnw clean install  # Download dependencies
```

### `.env` (Root)
Database credentials:
```
MYSQL_USER=tooluser
MYSQL_PASSWORD=toolpassword
MYSQL_DATABASE=assetsphere
```

**Change these for production.**

### `docker-compose.yml`
Defines all services. Ports, volumes, environment variables.
- Don't usually edit unless changing ports or adding services

### `application.properties` (Backend)
Backend configuration file. Database URL, port, logging, etc.

### `.env` Files in Frontend Folders
API base URL for React apps.
```
VITE_API_BASE_URL=http://localhost:8080
```

## Common Tasks

### Backend: Add new entity (e.g., Orders)
1. Create `Order.java` in `entity/`
2. Create `OrderDto.java` in `dto/`
3. Create `OrderRepository.java` in `repository/`
4. Create `OrderService.java` in `service/`
5. Create `OrderController.java` in `controller/`
6. Restart backend
7. Test at Swagger UI

### Backend: Add complex validation
Edit the service layer: `backend/src/main/java/com/toolrental/service/*.java`

### Admin: Add new page (e.g., Reports)
1. Create `Reports.tsx` in `admin-frontend/src/pages/`
2. Add route in `App.tsx`
3. Add link in sidebar
4. Restart container

### Admin: Hide/show element based on user role
```typescript
{user?.userType === 'ADMIN' && <button>Delete</button>}
```

### Database: View data directly
```bash
docker-compose exec mysql mysql -u tooluser -p assetsphere
# Then: SELECT * FROM items;
```

Or use http://localhost:8081 (Adminer UI)

## Development (Local, Not Docker)

### Backend
```bash
cd backend
./mvnw spring-boot:run
# Runs on http://localhost:8080
```

### Admin Frontend
```bash
cd admin-frontend
npm install
npm run dev
# Runs on http://localhost:3001
```

### Customer Frontend
```bash
cd customer-frontend
npm install
npm run dev
# Runs on http://localhost:3000
```

Changes reload automatically (hot reload).

## Testing

### Test API
Go to http://localhost:8080/swagger-ui/
- All endpoints listed
- Click "Try it out"
- See responses

### Test Admin
1. Go to http://localhost:3001
2. Login: admin / admin123
3. Create items, categories, users
4. Check delete button appears only for ADMIN

### Test Customer
1. Go to http://localhost:3000
2. Browse items
3. Search
4. View details

## Debug

### See what's happening
```bash
docker-compose logs -f              # All services
docker-compose logs -f backend       # Just backend
docker-compose logs -f admin-frontend
```

### Backend not responding
```bash
docker-compose restart backend
docker-compose logs -f backend       # See errors
```

### Database wrong
```bash
docker-compose logs -f mysql
docker-compose restart mysql
```

### Frontend not connecting
- Check API URL in `.env` or `docker-compose.yml`
- Verify backend running: `curl http://localhost:8080/swagger-ui/`
- Check browser Network tab for failed requests

### Reset everything
```bash
docker-compose down -v    # Delete containers + data
docker-compose up -d      # Start fresh
```

## Credentials

```
Admin:  admin / admin123 (ADMIN role)
Editor: editor / Editor123456 (EDITOR role - can create, not delete)
```

Create editor in admin dashboard or via API.

## Database

**Auto-created from code:**
- `users` - User accounts
- `categories` - Item categories
- `items` - Inventory items

Schema defined in `backend/src/main/java/com/toolrental/entity/`

**Sample data:** `mysql-init/01-init.sql`

## Architecture

```
Frontend (React)
    ↓ (HTTP)
Backend (Spring Boot)
    ↓ (JDBC)
Database (MySQL)
```

Frontend → API → Database

Data flows:
1. Frontend calls API endpoint
2. Controller receives request
3. Service validates + processes
4. Repository queries database
5. Response sent back as JSON

## Most Important Files

| File | What It Does | When to Edit |
|------|-----------|--------------|
| `backend/src/main/java/com/toolrental/entity/*.java` | Database schemas | Add new table column |
| `backend/src/main/java/com/toolrental/controller/*.java` | API endpoints | Add new endpoint |
| `backend/src/main/java/com/toolrental/service/*.java` | Business logic | Add validation/logic |
| `backend/pom.xml` | Java dependencies | Add new library |
| `admin-frontend/src/pages/*.tsx` | Dashboard pages | Change UI/add features |
| `admin-frontend/src/App.css` | Styling | Change colors/layout |
| `customer-frontend/src/App.tsx` | Browse page | Everything (single file) |
| `docker-compose.yml` | Service definitions | Change ports/add services |
| `.env` | Credentials | Change for production |

## Documentation

Full details:
- **Backend:** [backend/README.md](backend/README.md)
- **Admin Dashboard:** [admin-frontend/README.md](admin-frontend/README.md)
- **Customer Frontend:** [customer-frontend/README.md](customer-frontend/README.md)

API testing: http://localhost:8080/swagger-ui/

## Production

Before deploying:
1. Change `.env` credentials (strong passwords)
2. Set `docker-compose.yml` to production image versions
3. Configure CORS in `backend/src/main/java/com/toolrental/config/CorsConfig.java`
4. Set `SPRING_JPA_HIBERNATE_DDL_AUTO=validate` in `.env`
5. Setup database backups
6. Use HTTPS

See [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) for details.
