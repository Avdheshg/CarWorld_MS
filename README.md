# CarWorld Catalog Service

First Spring Boot microservice for the CarWorld migration. It owns the new/used vehicle catalog and its PostgreSQL data. It is independent of the Express app and uses Spring JDBC (`JdbcTemplate`) rather than an ORM.

## Run locally

Requirements: Java 17+, Maven 3.9+, and Docker Compose.

```sh
docker compose up -d postgres
mvn spring-boot:run
```

The service listens on port `8081`. On startup it creates the table and inserts the catalog seed entries. Connection settings can be overridden with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `SERVER_PORT`.

## Order Service

The independent Spring Boot Order Service lives in `order-service/` and listens on port `8083`. Start its database with `docker compose up -d order-postgres`, then run `cd order-service && mvn spring-boot:run`. It uses a separate PostgreSQL database on port `5434`; set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` to override these defaults.

The service validates Identity JWTs using the same `IDENTITY_JWT_SECRET` and `IDENTITY_JWT_ISSUER` settings as Catalog and Identity. On order creation it looks up the vehicle through Catalog (`CATALOG_BASE_URL`, default `http://localhost:8081`) and records the vehicle ID and catalog price. The price is retained as the agreed order amount, even if the catalog price changes later. Further vehicle details can be fetched from Catalog using the vehicle ID. The service does not create payment sessions; payment is owned by the separate Payment Service.

Order endpoints (all require `Authorization: Bearer <access-token>`):

- `POST /api/v1/orders` with `{ "condition": "new", "vehicleName": "kona" }` creates an order in `PENDING_PAYMENT`.
- `GET /api/v1/orders` lists the signed-in user's orders.
- `GET /api/v1/orders/{id}` retrieves one of the signed-in user's orders.
- `PATCH /api/v1/orders/{id}/cancel` cancels an order awaiting payment.

Prices retain the Catalog Service's CarWorld unit (lakhs); the Payment Service must agree on conversion and currency handling when it charges an order.

## Payment Service

The hosted Checkout Payment Service is in `payment-service/` and listens on port `8084`. It uses Stripe Checkout, so CarWorld never handles card details. Start its database with `docker compose up -d payment-postgres`, then run `cd payment-service && STRIPE_SECRET_KEY=sk_test_... mvn spring-boot:run`. Set the same `IDENTITY_JWT_SECRET`, `IDENTITY_JWT_ISSUER`, and `PAYMENT_SERVICE_TOKEN` in Payment and Order Services; also configure `ORDER_BASE_URL` if needed. Set `PAYMENT_SUCCESS_URL` and `PAYMENT_CANCEL_URL` to pages in the frontend that handles the Checkout redirects.

Create a Checkout Session with `POST /api/v1/payments/checkout`, an Identity access token, and `{ "orderId": "<pending-order-uuid>" }`. The response includes Stripe's hosted `checkoutUrl`; redirect the customer there. The Payment Service loads the order through Order Service using that customer's token, so clients cannot set or alter the amount. For now, creating a Checkout Session immediately marks the payment `COMPLETED` and the order `PAID`, without checking whether the customer actually paid. This is a temporary development behavior only. TODO: implement and verify Stripe webhooks before relying on payment completion, especially before production deployment. The Order Service's internal payment callback is protected with the shared `PAYMENT_SERVICE_TOKEN`.

## Identity integration

Every Catalog endpoint requires a valid JWT in the `Authorization: Bearer <token>` header. The service validates the token signature and issuer locally; it does not call the Identity Service on each catalog request.

Run the Identity Service on port `8082` and Catalog on `8081`. Both apps must use the exact same `IDENTITY_JWT_SECRET` and `IDENTITY_JWT_ISSUER` values. They have matching local development defaults. If you override either variable, set the same value in both applications. Create or log in a user through Identity first, then send the returned `accessToken` with Catalog requests.

Requests without a token, or with an expired, malformed, incorrectly signed, or wrong-issuer token, receive `401 Unauthorized`.

## API

- `GET /api/v1/catalog/new` — list new cars
- `GET /api/v1/catalog/used` — list used cars
- `GET /api/v1/catalog/{new|used}/{name}` — get a car by its catalog name

List query parameters:

- `brand`, `bodyType`, `fuelType` — exact, case-insensitive filters
- `minPrice`, `maxPrice`, `minMileage`, `maxMileage` — numeric ranges
- `sort` — `price`, `mileage`, `rating`, `engine`, `seatingCapacity`, `travel`, `emi`, or `name`; prefix with `-` for descending order
- `page` (default `1`), `size` (default `9`, maximum `100`)

Example:

```sh
curl -H 'Authorization: Bearer <access-token>' \
  'http://localhost:8081/api/v1/catalog/new?brand=Hyundai&minPrice=5&sort=-rating&page=1&size=9'
```

The list response contains `items`, `page`, `size`, `totalItems`, and `totalPages`. Car prices retain the original CarWorld unit (lakhs). IDs are UUIDs. New-only fields such as rating and engine, and used-only fields such as travel, city, and EMI are nullable.

## Layout

- `controller` — HTTP API and request validation
- `service` — catalog operations
- `repository` — parameterized SQL through `JdbcTemplate`
- `model` — vehicle representation and new/used condition
- `schema.sql`, `data.sql` — local database initialization

The seed data is for local development. The next migration step can connect the Express UI to the protected Catalog API.
