# Deployment Guide

Production deployment checklist and essentials.

## Production .env

```env
# Database
MYSQL_ROOT_PASSWORD=<strong-random-password>
MYSQL_DATABASE=assetsphere_prod
MYSQL_USER=produser
MYSQL_PASSWORD=<strong-random-password>

# Backend
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/assetsphere_prod
SPRING_DATASOURCE_USERNAME=produser
SPRING_DATASOURCE_PASSWORD=<strong-random-password>
SPRING_JPA_HIBERNATE_DDL_AUTO=validate
SERVER_PORT=8080

# Frontend
VITE_API_BASE_URL=https://api.yourdomain.com
```

## Deployment Steps

1. **Prepare server:**
   ```bash
   sudo apt update && sudo apt upgrade -y
   curl -fsSL https://get.docker.com -o get-docker.sh
   sudo sh get-docker.sh
   ```

2. **Deploy application:**
   ```bash
   git clone <repo-url> /opt/assetsphere
   cd /opt/assetsphere
   cp .env.example .env
   # Edit .env with production values
   docker-compose up -d
   ```

3. **Verify:**
   ```bash
   docker-compose ps
   docker-compose logs
   curl http://localhost:8080/swagger-ui/
   ```

## Backup Database

```bash
# Create backup
docker-compose exec -T mysql mysqldump \
  -u$MYSQL_USER -p$MYSQL_PASSWORD \
  assetsphere_prod > backup.sql

# Restore from backup
docker-compose exec -T mysql mysql \
  -u$MYSQL_USER -p$MYSQL_PASSWORD \
  assetsphere_prod < backup.sql
```

## Security Checklist

- [ ] Change all default passwords
- [ ] Use strong database password
- [ ] Enable HTTPS/SSL (use Let's Encrypt)
- [ ] Configure firewall (allow only 80, 443)
- [ ] Set up database backups (daily)
- [ ] Monitor logs and performance
- [ ] Use environment variables for secrets
- [ ] Keep Docker images updated

## Scale Services

```bash
# Scale backend to 3 instances
docker-compose up -d --scale backend=3
```

NGINX will load balance across instances.

## Monitoring

```bash
# Check service status
docker-compose ps

# View logs
docker-compose logs -f

# Check resource usage
docker stats

# Database size
docker-compose exec mysql du -sh /var/lib/mysql
```

## Rollback

```bash
# Stop current version
docker-compose down

# Revert to previous commit
git checkout <previous-commit>

# Rebuild and restart
docker-compose build
docker-compose up -d
```

## Common Issues

**Port conflicts:**
```bash
lsof -ti:8080 | xargs kill -9
docker-compose up -d
```

**Database connection error:**
```bash
docker-compose logs mysql
docker-compose restart mysql
```

**Out of disk space:**
```bash
docker system prune -a
```

**Stuck containers:**
```bash
docker-compose down -v
docker-compose up -d
```

## Additional Resources

- [Docker Compose docs](https://docs.docker.com/compose/)
- [MySQL docs](https://dev.mysql.com/doc/)
- See [../README.md](../README.md) for full project info
