# Food Delivery API

Java 17, Spring Boot 3.3, Maven, PostgreSQL, and stateless JWT authentication.

## Run locally

Create a PostgreSQL database named `food_delivery`, then from `backend/` run:

```sh
mvn spring-boot:run
```

Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `FRONTEND_URL`, and `PORT` to override defaults. Use a strong random `JWT_SECRET` of at least 32 bytes outside local development. Hibernate updates the schema on startup. The data seeder creates demo users, restaurants, categories, menu items, and coupons when the corresponding tables are empty.

Demo accounts: `admin@demo.com` / `admin123` and `customer@demo.com` / `demo123`. Change these before exposing a seeded environment publicly.

Swagger UI: `/swagger-ui.html`; health check: `/api/health`.

Build the container from this directory with `docker build -t food-delivery-api .`. The image listens on port 8081 and honors the `PORT` environment variable through Spring Boot.
