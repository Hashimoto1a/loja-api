# Store-api

![CI](https://github.com/Hashimoto1a/loja-api/actions/workflows/ci.yml/badge.svg)

A REST API for order management (mini e-commerce) built with Java and Spring Boot, featuring JWT authentication.

## Technologies
Java 21, String Boot, Spring Security (JWT), Spring Data JPA, PostgreSQL, Flyway, Docker Compose, GitHub Actions.

## How to Run
Prerequisites: Java 21 and Docker.

```bash
https://github.com/Hashimoto1a/loja-api.git
cd Store-api
./mvnw spring-boot:run
```

PostgreSQL starts automatically via Docker Compose.

## EndPoints
| Method | Route             | Description                  | Auth |
|--------|------------------|----------------------------|------|
| POST   | /auth/register   | User registration        | No  |
| POST   | /auth/login      | Login, returns a JWT       | No  |
| GET    | /users/me        | Authenticated user details    | yes  |

## Roadmap
-[x] JWT authentication
-[ ] Product catalog
-[ ] Orders and inventory management
-[ ] Asynchronous events with RabbitMQ
