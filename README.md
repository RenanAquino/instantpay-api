# InstantPay API

A REST API built with Java and Spring Boot to simulate payment operations inspired by Brazil's Pix instant payment system. The project follows a modular monolith architecture, focusing on business rules, security, data consistency, and concurrency control.

The goal is to apply backend development concepts in a scenario involving digital wallets, transfers between users, and financial transaction records.

## Technologies

- Java 17
- Spring Boot 4.1.1
- Spring Data JPA
- Spring Security
- JWT (Auth0 Java JWT)
- MySQL 8.4
- Flyway
- Spring Modulith (module boundary verification)
- springdoc-openapi (Swagger UI)
- Maven
- Docker Compose

## Features

- User registration, retrieval, updates, and account closure.
- JWT-based user authentication.
- Automatic wallet creation for new users.
- Wallet balance retrieval.
- Transfers between wallets using the recipient's email address as a Pix key.
- Idempotency control to prevent duplicate transfer processing.
- Pessimistic wallet locking during transfers to reduce concurrency issues.
- Transaction management for financial operations.
- Debit and credit records stored in a ledger.
- Transfer history and transaction record retrieval.
- Exception handling with specific HTTP responses.
- Interactive API documentation with Swagger UI.

## Project Structure

The project follows a modular monolith architecture, separating responsibilities by domain.

```text
com.instantpay.app
├── auth        login endpoint
├── security    JWT filter, token service, Spring Security and OpenAPI config
├── user        accounts; public API: UserAccounts, AuthenticatedUser, UserCreatedEvent
├── payments    wallet, transfer and ledger
└── shared      common error responses (open module)
```

```mermaid
flowchart LR
    auth -->|uses| security
    auth -->|uses| user
    security -->|uses| user
    payments -->|uses| user
    payments -.->|listens to UserCreatedEvent| user
    security & user & payments --> shared
```

Each module exposes only the types in its root package. Entities, repositories and services live in subpackages and are internal to the module. Modules refer to each other by ID (`UUID`), never by entity.

These boundaries are enforced by [Spring Modulith](https://spring.io/projects/spring-modulith): `ModularityTests` fails the build if a module reaches into another module's internals or if a dependency cycle appears. The same test generates PlantUML diagrams of the modules in `target/spring-modulith-docs/`.

## Getting Started

### Prerequisites

- Java 17
- Docker and Docker Compose
- Maven (optional, since the project includes the Maven Wrapper)

### 1. Clone the repository

```bash
git clone https://github.com/RenanAquino/instantpay-api.git
cd instantpay-api
```

### 2. Start MySQL

The project includes a `compose.yaml` file to start a MySQL 8.4 instance.

```bash
docker compose up -d
```

Database configuration used by Docker Compose:

| Setting | Value |
|---|---|
| Database | `instantpay` |
| Username | `instantpay` |
| Password | `instantpay` |
| Port | `3306` |
| Root password | `root` |

These credentials are intended for local development only.

### 3. Configuration

No changes are needed to run locally. `application.properties` already points to the Docker Compose database, and Flyway creates the schema on startup.

The JWT signing secret is read from the `JWT_SECRET` environment variable. When it is not set, a development default is used, which is fine locally but must be replaced anywhere else:

```bash
export JWT_SECRET=your-own-long-random-secret
```

### 4. Run the application

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```bash
mvnw.cmd spring-boot:run
```

By default, the API is available at:

```text
http://localhost:8080
```

### 5. Explore the API with Swagger UI

Open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) to browse and call every endpoint from the browser.

1. Create a user with `POST /api/users`.
2. Log in with `POST /api/auth/login` and copy the `token` from the response.
3. Click **Authorize**, paste the token (without the `Bearer` prefix) and confirm.

Protected endpoints now send the token automatically. The raw OpenAPI document is available at `/v3/api-docs`.

## API Endpoints

Protected endpoints require authentication. Include the JWT in the request header:

```http
Authorization: Bearer YOUR_TOKEN
```

### Authentication

| Method | Route | Description | Authentication |
|---|---|---|---|
| POST | `/api/auth/login` | Authenticates a user and returns a JWT | No |

### Users

| Method | Route | Description | Authentication |
|---|---|---|---|
| POST | `/api/users` | Registers a new user | No |
| GET | `/api/users` | Retrieves the authenticated user's information | Yes |
| PUT | `/api/users` | Updates user information | Yes |
| PATCH | `/api/users/close` | Closes the user's account | Yes |

### Wallets

| Method | Route | Description | Authentication |
|---|---|---|---|
| GET | `/api/wallets` | Retrieves the authenticated user's wallet | Yes |

### Transfers

| Method | Route | Description | Authentication |
|---|---|---|---|
| POST | `/api/transfers` | Creates a transfer | Yes |
| GET | `/api/transfers` | Lists the user's transfers | Yes |
| GET | `/api/transfers/{transferId}` | Retrieves a specific transfer | Yes |

### Ledger

| Method | Route | Description | Authentication |
|---|---|---|---|
| GET | `/api/ledger-entries` | Retrieves wallet transaction records | Yes |

## Usage Examples

The following examples use `curl`.

### Register a user

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John",
    "email": "john@example.com",
    "password": "password123"
  }'
```

### Log in

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "password123"
  }'
```

The response contains a JWT that must be included in subsequent authenticated requests.

### Add balance for local testing

Every wallet starts with a zero balance and the API has no deposit endpoint yet. To try a successful transfer locally, add balance to a wallet directly in the database:

```bash
docker exec instantpay-mysql mysql -uinstantpay -pinstantpay instantpay \
  -e "UPDATE wallets w JOIN users u ON u.id = w.user_id SET w.balance = 100.00 WHERE u.email = 'john@example.com';"
```

### Make a transfer

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "idempotencyKey": "550e8400-e29b-41d4-a716-446655440000",
    "receiverEmail": "recipient@example.com",
    "amount": 10.00
  }'
```

The idempotency key must be a unique UUID for each operation. Reusing a key that has already been processed prevents the creation of a duplicate transfer.

## Business Rules

- Each user has one wallet.
- The user's email address is used as the key for receiving transfers.
- Transfers to the same wallet are not allowed.
- Transfer amounts must be greater than zero.
- The sender must have sufficient funds.
- Each transfer has a unique idempotency key.
- Transfer operations are executed within a database transaction.
- Wallets are locked during transfers. Locks are acquired in a consistent order to reduce the risk of deadlocks.
- Each completed transfer generates two ledger entries: a debit from the sender's wallet and a credit to the recipient's wallet.

## Design Decisions

**Pessimistic locking instead of optimistic locking.** In a transfer, contention on the same wallet is the expected case, not the exception. Waiting for a row lock (`SELECT ... FOR UPDATE`) is cheaper and simpler than detecting a conflict and retrying the whole operation.

**Locks acquired in a fixed order.** Both wallets are locked in ascending ID order. If A sends to B while B sends to A, both transactions request the same lock first, so they wait for each other instead of deadlocking.

**Idempotency key on every transfer.** Network retries are normal for payment clients. The key is unique in the database, so the same request can be sent twice without moving money twice; the second call returns `409 Conflict`.

**Failed transfers recorded in a separate transaction.** A failed transfer rolls back its own transaction. The failure is written with `REQUIRES_NEW`, so the record of the attempt survives that rollback and the history shows what was tried.

**Double-entry ledger.** The wallet balance is the current state; the ledger is the history that explains it. Every completed transfer writes one debit and one credit, so balances can always be reconciled against ledger entries.

**Wallet, transfer and ledger in one module.** These three change together inside a single database transaction. Splitting them into separate modules would force each one to expose its internals to the others, so they form the `payments` module.

**Wallet created through an event.** When a user signs up, the `user` module publishes `UserCreatedEvent` and `payments` creates the wallet. The listener runs synchronously in the same transaction, so a failure rolls the new user back too, and `user` does not need to know that wallets exist.

## Tests

Run the automated tests with:

```bash
./mvnw test
```

The suite includes unit tests for the services and `ModularityTests`, which verifies the module boundaries with Spring Modulith.

In addition to automated tests, the main API flows were validated using HTTP requests with `curl`, including:

- User registration and authentication.
- User and wallet retrieval.
- Successful transfers.
- Transfers with insufficient funds.
- Transfer history retrieval.
- Ledger entry retrieval.
- User updates and account closure.

## Notes

InstantPay is a learning and portfolio project. It simulates payment operations and does not process real financial transactions.

The Docker Compose credentials are intended exclusively for local development and must not be used in production environments.

## Author

**Renan Aquino**

- GitHub: [RenanAquino](https://github.com/RenanAquino)
- LinkedIn: [Renan Aquino](https://www.linkedin.com/in/renan-vct-aquino)
- Portfolio: [devrenanaquino.vercel.app](https://devrenanaquino.vercel.app)