# CarWorld Catalog Service

First Spring Boot microservice for the CarWorld migration. It owns the new/used vehicle catalog and its PostgreSQL data. It is independent of the Express app and uses Spring JDBC (`JdbcTemplate`) rather than an ORM.

## Run locally

Requirements: Java 17+, Maven 3.9+, and Docker Compose.

```sh
docker compose up -d postgres
mvn spring-boot:run
```

The service listens on port `8081`. On startup it creates the table and inserts a few representative catalog entries. The seed statements are safe to rerun. Connection settings can be overridden with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `SERVER_PORT`.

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
curl 'http://localhost:8081/api/v1/catalog/new?brand=Hyundai&minPrice=5&sort=-rating&page=1&size=9'
```

The list response contains `items`, `page`, `size`, `totalItems`, and `totalPages`. Car prices retain the original CarWorld unit (lakhs). IDs are UUIDs. New-only fields such as rating and engine, and used-only fields such as travel, city, and EMI are nullable.

## Layout

- `controller` — HTTP API and request validation
- `service` — catalog operations
- `repository` — parameterized SQL through `JdbcTemplate`
- `model` — vehicle representation and new/used condition
- `schema.sql`, `data.sql` — local database initialization

The current seed is intentionally small for the first incremental slice. The next migration step can import the complete existing JSON catalogs and connect the Express UI to these endpoints.
