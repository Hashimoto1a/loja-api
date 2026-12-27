# Store-api

![CI](https://github.com/Hashimoto1a/loja-api/actions/workflows/ci.yml/badge.svg)

A REST API for order management (mini e-commerce) built with Java and Spring Boot, featuring JWT authentication.

## Technologies
Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA, PostgreSQL, Flyway, Docker Compose, GitHub Actions.

## How to Run
Prerequisites: Java 21 and Docker.

```bash
git clone https://github.com/Hashimoto1a/loja-api.git
cd loja-api
./mvnw spring-boot:run
```

PostgreSQL starts automatically via Docker Compose.

## Configuration
For local development, an admin user is created on startup using the defaults defined in 'application.ymal'

| Variable  | Default  |
|--------------|------------|
| ADMIN_EMAIL| admin@gmail.com|
| ADMIN_PASSWORD| admin12345|

**Development only.** In any real deployment, set "ADMIN_EMAIL", "ADMIN_PASSWORD" and "JWT_SECRET" as environment variable. Never reuse the defaults above.

## Endpoints
| Method | Route             | Description                  | Auth |
|--------|-------------------|----------------------------------------|----------|
| POST| /auth/register| User registration| No  |
| POST| /auth/login| Login, returns a JWT| No  |
| GET | /users/me| Authenticated user details | Yes  |
| GET| /products | List products (pagination and filters) | No|
| GET| /products/{id}| Products details| No|
| POST| /products| Create product| Yes (Adm)|
| PUT| /products/{id} | Update product| Yes (Adm)|
| DELETE| /products/{id}| Deactivate product (soft delete)| Yes (Adm)|
| GET| /categories | List categories | No|
| POST| /categories| Create category| Yes (Adm)|
| PUT| /categories/{id} | Update category| Yes (Adm)|
| DELETE| /categories/{id}| Delete category (if it has no products)| Yes (Adm)|



## Roadmap
- [x] JWT authentication
- [x] Product catalog
- [ ] Orders and inventory management
- [ ] Asynchronous events with RabbitMQ
