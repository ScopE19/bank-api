# Bank API

A learning project: a banking backend built with Java 21, Spring Boot, PostgreSQL and Spring Security.

I built it to practice OOP, SOLID, ACID transactions and secure API design.

## Features

- User registration and login (BCrypt password hashing, JWT access tokens)
- Open accounts, deposit, withdraw and transfer money
- Paged transaction history
- Safe under concurrency: row locking, no lost updates, no deadlocks
- Idempotent transfers via an `Idempotency-Key` header
- Ownership checks: users can only access their own accounts

## Tech stack

Java 21, Spring Boot 4, Spring Data JPA, Spring Security (JWT), PostgreSQL 17, Flyway, JUnit 5, Testcontainers, GitHub Actions, Docker Compose.

## Getting started

You need JDK 21 and Docker installed.

```bash
# 1. Clone
git clone https://github.com/<your-username>/bank-api.git
cd bank-api

# 2. Create your local config and edit the values
cp .env.example .env

# 3. Start PostgreSQL
docker compose up -d

# 4. Run the app (http://localhost:8080)
./mvnw spring-boot:run
```

In `.env`, set `DB_PASSWORD` and set `JWT_SECRET` to a random string of at least 32 characters (for example, the output of `openssl rand -base64 48`). The `.env` file is ignored by Git and must never be committed.

## Running the tests

Docker must be running, because the tests start a real PostgreSQL container.

```bash
./mvnw verify
```

## API

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/v1/auth/register` | public | Create a user |
| POST | `/api/v1/auth/login` | public | Get a JWT access token |
| GET | `/api/v1/auth/me` | JWT | Current user |
| POST | `/api/v1/accounts` | JWT | Open an account |
| GET | `/api/v1/accounts` | JWT | List my accounts |
| GET | `/api/v1/accounts/{accountNumber}` | JWT | Get one of my accounts |
| POST | `/api/v1/accounts/{accountNumber}/deposits` | JWT | Deposit |
| POST | `/api/v1/accounts/{accountNumber}/withdrawals` | JWT | Withdraw |
| POST | `/api/v1/transfers` | JWT | Transfer (optional `Idempotency-Key` header) |
| GET | `/api/v1/accounts/{accountNumber}/transactions` | JWT | Paged history |

Send the token as `Authorization: Bearer <token>`. Example requests are in `requests.http` (IntelliJ HTTP client).

## Project structure

```
src/main/java/com/example/bank
├── account       accounts and their rules
├── auth          login, registration endpoints, JWT creation
├── common        Money, error handling
├── config        security and JWT configuration
├── transaction   deposits, withdrawals, transfers, history
└── user          users
```

## Status

Work in progress. Next: login rate limiting, refresh tokens, React frontend.