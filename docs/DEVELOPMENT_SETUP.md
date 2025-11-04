# Development Setup Guide - AssetSphere

This guide covers setting up the AssetSphere development environment on your local machine.

## Prerequisites

### Required
- **Java 17+** - JDK for backend development
- **Node.js 18+** - JavaScript runtime for frontends
- **MySQL 8.0** - Database (or use Docker)
- **Git** - Version control
- **Docker & Docker Compose** - For containerized development (recommended)

### Optional
- **IDE** - IntelliJ IDEA, VS Code, or Eclipse
- **Postman/Insomnia** - API testing tools
- **MySQL Workbench** - Database GUI tool

## Installation

### macOS

```bash
# Using Homebrew
brew install java@17
brew install node@18
brew install mysql
brew install git
brew install docker

# Verify installations
java -version
node --version
npm --version
mysql --version
git --version
docker --version
```

### Ubuntu/Debian

```bash
# Update package manager
sudo apt update && sudo apt upgrade -y

# Install Java
sudo apt install openjdk-17-jdk

# Install Node.js
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt install nodejs

# Install MySQL
sudo apt install mysql-server

# Install Git
sudo apt install git

# Install Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
```

### Windows

1. **Java**: Download from [oracle.com](https://www.oracle.com/java/technologies/downloads/#java17)
2. **Node.js**: Download from [nodejs.org](https://nodejs.org/)
3. **MySQL**: Download from [mysql.com](https://dev.mysql.com/downloads/)
4. **Git**: Download from [git-scm.com](https://git-scm.com/)
5. **Docker**: Download from [docker.com](https://www.docker.com/)

## Option 1: Docker Compose Development (Recommended)

### Setup
```bash
# Clone repository
git clone <repo-url>
cd javaReactSkeleton

# Copy environment file
cp .env.example .env

# Start all services
docker-compose up -d

# Verify services
docker-compose ps
```

### Access Services
- **Customer Frontend:** http://localhost:3000
- **Admin Frontend:** http://localhost:3001
- **Backend API:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui/
- **Database Admin:** http://localhost:8081

### Development Workflow
```bash
# View logs (all services)
docker-compose logs -f

# View logs (specific service)
docker-compose logs -f backend
docker-compose logs -f customer-frontend

# Restart a service
docker-compose restart backend

# Stop all services
docker-compose down

# Rebuild images
docker-compose build

# Full restart (clean volumes)
docker-compose down -v
docker-compose up -d
```

## Option 2: Local Development Setup

### Backend Setup

```bash
# Navigate to backend
cd backend

# Build project
./mvnw clean package -DskipTests

# Run application
./mvnw spring-boot:run

# Or run JAR directly
java -jar target/tool-rental-0.0.1-SNAPSHOT.jar
```

**Backend will be available at:** http://localhost:8080

### Database Setup (Local MySQL)

```bash
# Start MySQL service
# macOS
brew services start mysql

# Ubuntu
sudo service mysql start

# Windows
# Start via Services or command line: `net start MySQL80`

# Connect to MySQL
mysql -u root -p

# Create database and user
CREATE DATABASE assetsphere;
CREATE USER 'tooluser'@'localhost' IDENTIFIED BY 'toolpassword';
GRANT ALL PRIVILEGES ON assetsphere.* TO 'tooluser'@'localhost';
FLUSH PRIVILEGES;

# Import sample data
mysql -u tooluser -p assetsphere < mysql-init/01-init.sql
```

**Update backend configuration:**
```properties
# backend/src/main/resources/application.properties
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/assetsphere
SPRING_DATASOURCE_USERNAME=tooluser
SPRING_DATASOURCE_PASSWORD=toolpassword
```

### Admin Frontend Setup

```bash
# Navigate to admin frontend
cd admin-frontend

# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

**Admin Frontend will be available at:** http://localhost:3001

### Customer Frontend Setup

```bash
# Navigate to customer frontend
cd customer-frontend

# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

**Customer Frontend will be available at:** http://localhost:3000

## IDE Setup

### IntelliJ IDEA (Backend)

1. **Open Project:**
   - File → Open → Select `backend` folder
   - Select JDK 17 when prompted

2. **Configure Maven:**
   - File → Project Structure → Project Settings
   - Set SDK to Java 17

3. **Run Backend:**
   - Click Run button or press Shift+F10
   - Or use Maven: mvn spring-boot:run

4. **Debug Backend:**
   - Set breakpoints (click on line number)
   - Click Debug button (Shift+F9)

### VS Code (Frontend)

1. **Open Project:**
   - File → Open Folder → Select `admin-frontend` or `customer-frontend`

2. **Install Extensions:**
   - ES7+ React/Redux/React-Native snippets
   - Prettier - Code formatter
   - ESLint
   - Thunder Client or REST Client for API testing

3. **Run Frontend:**
   - Terminal → New Terminal
   - `npm install`
   - `npm run dev`

4. **Debug Frontend:**
   - Chrome: F12 → Sources tab
   - VS Code: Install Debugger for Chrome extension

## Environment Variables

### Backend (application.properties)

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/assetsphere
spring.datasource.username=tooluser
spring.datasource.password=toolpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true

# Server
server.port=8080

# Logging
logging.level.root=INFO
logging.level.com.toolrental=DEBUG
```

### Frontend (.env)

```env
VITE_API_BASE_URL=http://localhost:8080
```

## Development Workflow

### Backend Development

1. **Create new feature:**
   ```bash
   git checkout -b feature/new-feature
   ```

2. **Make changes:**
   - Add entity in `src/main/java/com/toolrental/entity/`
   - Add repository interface
   - Add service class with business logic
   - Add controller with REST endpoints
   - Add DTO for API responses

3. **Test API:**
   - Use Swagger UI: http://localhost:8080/swagger-ui/
   - Or use Postman/cURL

4. **Commit and push:**
   ```bash
   git add .
   git commit -m "feat: add new feature"
   git push origin feature/new-feature
   ```

### Frontend Development

1. **Create new component:**
   ```bash
   mkdir src/components/NewComponent
   touch src/components/NewComponent.tsx
   touch src/components/NewComponent.css
   ```

2. **Make changes:**
   - Write component code
   - Style with CSS
   - Import and use in pages

3. **Test locally:**
   - Frontend auto-reloads on save
   - Check browser console for errors

4. **Commit and push:**
   ```bash
   git add .
   git commit -m "feat: add new component"
   git push origin feature/new-feature
   ```

## Testing

### Backend Testing

```bash
cd backend

# Run all tests
./mvnw test

# Run specific test
./mvnw test -Dtest=UserControllerTest

# Run with coverage
./mvnw clean test jacoco:report
```

### Frontend Testing

```bash
cd admin-frontend

# Run tests (if configured)
npm test

# Run specific test file
npm test -- UserDetail.test.tsx
```

### API Testing with Postman

1. **Import collection:**
   - File → Import → Select `postman_collection.json` (if available)

2. **Create requests:**
   - POST /api/auth/login
   - GET /api/items
   - POST /api/items (create)
   - PUT /api/items/{id} (update)
   - DELETE /api/items/{id} (delete)

3. **Test scenarios:**
   - User login
   - CRUD operations
   - Authorization (ADMIN vs EDITOR)
   - Error handling

## Debugging

### Backend Debugging

```bash
# Run with debug port
./mvnw spring-boot:run \
  -Dspring-boot.run.arguments="--debug"

# Or in IntelliJ: Shift+F9
```

### Frontend Debugging

```bash
# Chrome DevTools
F12 → Console, Sources, Network tabs

# VS Code Debugger
- Install: Debugger for Chrome
- Create .vscode/launch.json
- Press F5 to start debugging
```

## Common Issues

### Port Already in Use

```bash
# Find and kill process
lsof -ti:8080 | xargs kill -9
lsof -ti:3000 | xargs kill -9
lsof -ti:3001 | xargs kill -9
```

### Database Connection Failed

```bash
# Check MySQL is running
mysql -u root -p

# If not running:
# macOS
brew services start mysql

# Ubuntu
sudo service mysql start
```

### Module Not Found Errors (Frontend)

```bash
# Clear node_modules and reinstall
rm -rf node_modules package-lock.json
npm install
```

### Java Version Issues

```bash
# Check Java version
java -version

# Set JAVA_HOME if needed
# macOS
export JAVA_HOME=$(/usr/libexec/java_home -v 17)

# Ubuntu
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64

# Windows (Command Prompt)
set JAVA_HOME=C:\Program Files\Java\jdk-17
```

### Hot Module Reloading Not Working

```bash
# Restart frontend server
npm run dev

# Or kill and restart
pkill -f "node.*dev"
npm run dev
```

## Best Practices

### Backend
- Write tests for new features
- Use meaningful variable and method names
- Document complex business logic with comments
- Follow Spring Boot conventions
- Use appropriate HTTP status codes

### Frontend
- Use TypeScript for type safety
- Keep components small and focused
- Use React hooks effectively
- Follow naming conventions (PascalCase for components)
- Add loading and error states

### General
- Commit frequently with clear messages
- Keep commits focused on single feature
- Use feature branches for new work
- Write descriptive commit messages
- Review code before committing

## Performance Tips

### Backend
- Use appropriate indexes on database columns
- Implement caching for frequently accessed data
- Use pagination for large result sets
- Monitor query performance

### Frontend
- Use React.memo for expensive components
- Implement lazy loading for routes
- Optimize images and assets
- Use development tools (React DevTools)

## Useful Commands

### Git
```bash
# Clone repository
git clone <repo-url>

# Create feature branch
git checkout -b feature/name

# View changes
git status
git diff

# Commit changes
git add .
git commit -m "message"

# Push changes
git push origin feature/name

# Pull latest changes
git pull origin main
```

### Maven
```bash
# Clean and build
./mvnw clean package

# Skip tests
./mvnw clean package -DskipTests

# Run specific test
./mvnw test -Dtest=TestClassName

# Install dependencies
./mvnw dependency:resolve
```

### npm
```bash
# Install dependencies
npm install

# Start dev server
npm run dev

# Build for production
npm run build

# Install new package
npm install package-name

# Update packages
npm update
```

### Docker
```bash
# Start services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Rebuild images
docker-compose build

# Execute command in container
docker-compose exec backend bash
```

## Resources

### Documentation
- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [React Docs](https://react.dev)
- [MySQL Docs](https://dev.mysql.com/doc/)
- [Docker Docs](https://docs.docker.com/)

### Tools
- [Postman](https://www.postman.com/) - API testing
- [IntelliJ IDEA](https://www.jetbrains.com/idea/) - Java IDE
- [VS Code](https://code.visualstudio.com/) - Code editor
- [MySQL Workbench](https://www.mysql.com/products/workbench/) - Database tool

## Next Steps

1. **Set up development environment** using Docker Compose or local setup
2. **Explore the codebase** - read README files
3. **Run the application** - verify all services work
4. **Test the API** - use Swagger UI or Postman
5. **Make a small change** - to get familiar with workflow
6. **Read architecture docs** - understand design patterns

---

**Last Updated:** 2024
**For Development Use**
