# Docker Setup for Stripe Payment Backend

## Quick Start

```bash
cd docker
docker-compose up -d
```

This starts a **PostgreSQL 16** container with:
- **Database**: `stripe_db`
- **Username**: `postgres`
- **Password**: `postgres`
- **Port**: `5432`

The `schema.sql` is automatically executed on first startup to create all tables.

## Commands

| Action | Command |
|--------|---------|
| Start | `docker-compose up -d` |
| Stop | `docker-compose down` |
| Stop + delete data | `docker-compose down -v` |
| View logs | `docker-compose logs -f postgres` |
| Connect via psql | `docker exec -it stripe_db psql -U postgres -d stripe_db` |

## Connect via DBeaver

| Field | Value |
|-------|-------|
| Host | `localhost` |
| Port | `5432` |
| Database | `stripe_db` |
| Username | `postgres` |
| Password | `postgres` |

## Spring Boot Config

The default `application.yaml` already points to this setup — no changes needed:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/stripe_db
    username: postgres
    password: postgres
```
