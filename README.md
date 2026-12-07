# account-ms

Task 26 Account service. It manages users and bank accounts in its own PostgreSQL database, issues JWTs, and supplies account details to [payment-ms](https://github.com/abbtechacademytasks/payment-ms) over HTTP.

## Run with Docker

```sh
docker compose up --build -d
docker compose logs -f account-ms
```

Swagger UI is at [localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html). PostgreSQL is published on host port 5432. If another PostgreSQL already uses that port, set `ACCOUNT_DB_PORT=15432` before running Compose. The app still connects to port 5432 inside its Compose network. If Docker Desktop cannot reach a loopback-bound app from the payment container, set `ACCOUNT_HTTP_BIND=0.0.0.0` before running Compose.

Compose enables the demo data by default. Each fixture below uses the public test password `Task26Demo123!`.

| Email | Role | Fixture accounts |
| --- | --- | --- |
| `ana@example.test` | USER | `AZ0000000000000001` active AZN, `AZ0000000000000002` blocked AZN, `AZ0000000000000004` active USD |
| `admin@example.test` | ADMIN | `AZ0000000000000003` active USD |

To try a protected operation in Swagger, run `POST /api/auth/login`, copy `accessToken`, and paste the token into **Authorize**. `GET /api/users` requires ADMIN. Account-number lookup permits the owner and ADMIN.

## Configuration

| Variable | Purpose |
| --- | --- |
| `ACCOUNT_DB_URL` | JDBC URL when starting Java directly. Compose uses the account-db service. |
| `ACCOUNT_DB_NAME`, `ACCOUNT_DB_USER`, `ACCOUNT_DB_PASSWORD` | Database settings. Compose supplies local development defaults. |
| `ACCOUNT_DB_PORT`, `ACCOUNT_HTTP_BIND` | Host PostgreSQL port and HTTP bind address for Compose. |
| `ACCOUNT_DATA_VOLUME` | Optional named volume for a separate demo database. |
| `JWT_SECRET` | Base64-encoded random secret of at least 32 bytes. When omitted in Docker, the container generates one at startup, so existing tokens expire on container restart. |
| `ACCOUNT_SEED_DEMO_DATA` | Enables the idempotent demo inserts. Defaults to true in Compose and false when launching Java directly. |

Set a persistent random JWT secret and custom database credentials for any shared environment. Start a fresh database with demo seeding disabled if it must contain only real accounts. Flyway creates the schema; Hibernate validates it at startup.

## Local build

With Java 21, run `./gradlew check bootJar` or `gradlew.bat check bootJar` on Windows. To start the jar directly, set the database connection variables and `JWT_SECRET`, then run `java -jar build/libs/account-ms.jar`.

## API

| Method | Path | Access |
| --- | --- | --- |
| POST | `/api/auth/register` | Public. Accepts `firstName`, `lastName`, `email`, and `password`. |
| POST | `/api/auth/login` | Public. Accepts `email` and `password` and returns a one-hour bearer token. |
| GET | `/api/users/me` | Authenticated |
| GET | `/api/users` | ADMIN |
| POST | `/api/accounts` | Authenticated. Accepts `currency` (AZN, USD, or EUR). |
| GET | `/api/accounts/my` | Authenticated |
| GET | `/api/accounts/by-number/{accountNumber}` | Owner or ADMIN |

Errors include `status`, `message`, `timestamp`, and `path`. The service logs `X-Request-Id` for each request and echoes it in the response. It creates a UUID when the incoming ID is absent or invalid.

The [cross-service verification script](https://github.com/abbtechacademytasks/payment-ms/blob/main/scripts/verify-task26.ps1) checks these endpoints, token claims, the BCrypt hash, and the account lookup from Payment.
