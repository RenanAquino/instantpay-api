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

## Project Structure

The project follows a modular monolith architecture, separating responsibilities by domain.

```text
com.instantpay.app
├── auth
├── user
├── wallet
├── transfer
├── ledger
└── shared
```

Each module contains its own responsibilities, such as controllers, services, repositories, models, DTOs, and exceptions.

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

### 3. Configure the application

Configure the MySQL connection in the application properties:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/instantpay
spring.datasource.username=instantpay
spring.datasource.password=instantpay
```

Also configure the secret used to generate and validate JWT tokens, according to the configuration expected by `TokenService`.

Database migrations are managed by Flyway.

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

## Tests

Run the automated tests with:

```bash
./mvnw test
```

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