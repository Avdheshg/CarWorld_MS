# CarWorld Identity Service

Independent Spring Boot service for account registration, login, JWT access tokens, current-user lookup, logout semantics, and email-based password reset. It owns its own PostgreSQL database and accesses it with `JdbcTemplate`.

## Start local dependencies

From the `carworld-java` directory, start the Identity database and local email inbox:

```sh
docker compose up -d identity-postgres mailpit
```

Start the service from `carworld-java/identity-service`:

```sh
mvn spring-boot:run
```

The API is on `http://localhost:8082`. Mailpit's inbox UI is at `http://localhost:8025`. PostgreSQL uses port `5433`, so the Catalog database on `5432` remains separate. `schema.sql` creates the identity-owned table when the service starts.

For local configuration, copy the needed values into your shell or IDE run configuration. Spring does not load `.env` by itself:

```text
IDENTITY_SERVER_PORT=8082
IDENTITY_DB_URL=jdbc:postgresql://localhost:5433/carworld_identity
IDENTITY_DB_USERNAME=carworld_identity
IDENTITY_DB_PASSWORD=carworld_identity_local
IDENTITY_JWT_SECRET=replace-with-at-least-32-random-characters
MAIL_HOST=localhost
MAIL_PORT=1025
```

The default JWT secret is only a local development fallback. Set a unique secret of at least 32 UTF-8 bytes outside local development. This starter uses HMAC JWT signing to keep the first implementation small; production microservices should move to asymmetric signing (for example RS256) so other services can validate tokens using a public key without receiving the signing secret.

## API

- `POST /api/v1/auth/register` — create account and return an access token (`201`)
- `POST /api/v1/auth/login` — verify credentials and return an access token
- `POST /api/v1/auth/logout` — stateless logout response (`204`); client must discard its token
- `POST /api/v1/auth/forgot-password` — request a one-time reset token; response does not reveal whether the email exists
- `POST /api/v1/auth/reset-password` — exchange a valid reset token and new password (`204`)
- `GET /api/v1/users/me` — return the authenticated user's safe profile; requires `Authorization: Bearer <accessToken>`

Passwords are BCrypt-hashed. Reset tokens are random, stored only as SHA-256 hashes, expire after 15 minutes, and are consumed atomically. Access tokens expire after 15 minutes by default. Logout does not revoke an already-issued JWT; it instructs the client to discard it. Existing access tokens can remain usable until expiry after a password reset.

Example registration body:

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "password": "correct-horse-battery",
  "passwordConfirm": "correct-horse-battery"
}
```

Example login body:

```json
{
  "email": "asha@example.com",
  "password": "correct-horse-battery"
}
```

The forgot-password email appears in the local Mailpit inbox. Copy its token into the reset request body:

```json
{
  "token": "token-from-email",
  "password": "a-new-correct-password",
  "passwordConfirm": "a-new-correct-password"
}
```

## Logging

Identity logs each HTTP request's method, path, response status, and duration. Service logs record account creation, login outcomes, and password-reset outcomes. Exception handlers log expected request failures as warnings and unexpected failures with a stack trace. The request filter does not log query values, request bodies, passwords, bearer tokens, email addresses, or reset tokens.

The package log level is `DEBUG`, and the console timestamp/thread/logger format matches the Catalog Service.
