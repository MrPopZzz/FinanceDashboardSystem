# Finance Dashboard System

A role-based finance dashboard backend built with **Spring Boot**, **Spring Security (JWT)**, **JPA**, and **MySQL**.

Built as an assignment submission for **Zorvyn Software**.

---

## Table of Contents

- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Roles and Access Control](#roles-and-access-control)
- [API Reference](#api-reference)
- [Setup and Running Locally](#setup-and-running-locally)
- [Running Tests](#running-tests)
- [Design Decisions and Assumptions](#design-decisions-and-assumptions)

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.4.1 |
| Security | Spring Security + JWT (jjwt 0.12.6) |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL 8 |
| Validation | Jakarta Bean Validation |
| Build Tool | Maven |
| Testing | JUnit 5 + Mockito + AssertJ |

---

## Architecture

The application follows a standard layered architecture with clean separation of concerns:

```
Controller → Service (Interface + Impl) → Repository → Entity
                ↕
            DTO ↔ Mapper
```

All requests pass through the JWT security filter before reaching controllers. Role-based access is enforced at two levels — URL patterns in `SecurityConfig` and method-level `@PreAuthorize` annotations on controllers.

---

## Project Structure

```
src/main/java/org/zorvyn/finance
├── controller
│   ├── BaseController.java
│   ├── AuthController.java
│   ├── UserController.java
│   ├── TransactionController.java
│   └── DashboardController.java
├── service
│   ├── AuthService.java
│   ├── UserService.java
│   ├── TransactionService.java
│   ├── DashboardService.java
│   └── impl/
│       ├── AuthServiceImpl.java
│       ├── UserServiceImpl.java
│       ├── TransactionServiceImpl.java
│       └── DashboardServiceImpl.java
├── repository
│   ├── UserRepository.java
│   └── TransactionRepository.java
├── entity
│   ├── User.java
│   └── Transaction.java
├── domain
│   ├── Role.java
│   ├── TransactionType.java
│   └── Category.java
├── dto
│   ├── request/
│   │   ├── LoginRequest.java
│   │   ├── RegisterRequest.java
│   │   ├── TransactionRequest.java
│   │   └── UpdateUserStatusRequest.java
│   └── response/
│       ├── AuthResponse.java
│       ├── UserResponse.java
│       ├── TransactionResponse.java
│       ├── DashboardResponse.java
│       └── MonthlyTrend.java
├── mapper
│   ├── UserMapper.java
│   └── TransactionMapper.java
├── security
│   ├── JwtUtil.java
│   ├── JwtAuthFilter.java
│   ├── UserDetailsServiceImpl.java
│   └── SecurityConfig.java
└── exception
    ├── ApiError.java
    ├── ResourceNotFoundException.java
    ├── DuplicateEmailException.java
    ├── UnauthorizedOperationException.java
    └── GlobalExceptionHandler.java
```

---

## Roles and Access Control

Three roles are supported. Access is enforced at both the URL filter level and the controller method level.

| Role | Permissions |
|---|---|
| `ADMIN` | Full access — manage users, create/update/delete transactions, view dashboard |
| `ANALYST` | Read-only access to transactions and dashboard summaries |
| `VIEWER` | Can authenticate but has no endpoint access currently. Architected for future read-only dashboard access — adding access requires only a role addition to `@PreAuthorize` expressions, no code restructuring needed. |

---

## API Reference

### Auth — public, no token required

| Method | Endpoint | Description | Request Body |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | `RegisterRequest` |
| POST | `/api/auth/login` | Login and receive JWT | `LoginRequest` |

**Register request:**
```json
{
  "fullName": "Sayan Admin",
  "email": "sayan@zorvyn.com",
  "password": "sayan123",
  "role": "ADMIN"
}
```

**Login request:**
```json
{
  "email": "sayan@zorvyn.com",
  "password": "sayan123"
}
```

**Login response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "email": "sayan@zorvyn.com",
  "role": "ADMIN",
  "fullName": "Sayan Admin"
}
```

Use the token as `Authorization: Bearer <token>` on all subsequent requests.

---

### Users — ADMIN only

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| PATCH | `/api/users/{id}/status` | Activate or deactivate a user |
| DELETE | `/api/users/{id}` | Delete a user |

**Update status request:**
```json
{
  "active": false
}
```

---

### Transactions — ADMIN (write), ADMIN + ANALYST (read)

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/api/transactions` | Create a transaction | ADMIN |
| GET | `/api/transactions` | Get all transactions | ADMIN, ANALYST |
| GET | `/api/transactions?type=&category=&from=&to=` | Filter transactions | ADMIN, ANALYST |
| GET | `/api/transactions/{id}` | Get transaction by ID | ADMIN, ANALYST |
| PUT | `/api/transactions/{id}` | Update a transaction | ADMIN |
| DELETE | `/api/transactions/{id}` | Soft delete a transaction | ADMIN |

**Transaction request:**
```json
{
  "amount": 50000.00,
  "type": "INCOME",
  "category": "SALARY",
  "date": "2025-04-01",
  "notes": "April salary credit"
}
```

**Filter examples:**
```
GET /api/transactions?type=INCOME
GET /api/transactions?category=FOOD
GET /api/transactions?from=2025-01-01&to=2025-04-30
GET /api/transactions?type=EXPENSE&from=2025-01-01&to=2025-04-30
```

**Valid types:** `INCOME`, `EXPENSE`

**Valid categories:** `SALARY`, `FREELANCE`, `INVESTMENT`, `FOOD`, `RENT`, `TRANSPORT`, `UTILITIES`, `ENTERTAINMENT`, `HEALTHCARE`, `OTHER`

---

### Dashboard — ADMIN + ANALYST

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/dashboard` | Get full dashboard summary |

**Response includes:**
- Total income, total expenses, net balance
- Category-wise totals (map of category → amount)
- Monthly trends for the last 6 months (income + expenses per month)
- 10 most recent transactions

---

## Setup and Running Locally

### Prerequisites

- Java 17
- Maven 3.8+
- MySQL 8

### Step 1 — Create the database

```sql
CREATE DATABASE IF NOT EXISTS financeDashboard;
```

### Step 2 — Clone the repository

```bash
git clone https://github.com/MrPopZzz/FinanceDashboardSystem.git
cd FinanceDashboardSystem
```

### Step 3 — Configure the database

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

All other properties are pre-configured.

### Step 4 — Run the application

```bash
mvn spring-boot:run
```

The application starts on `http://localhost:8080`.

Hibernate will auto-create the `users` and `transactions` tables on first run via `ddl-auto=update`.

### Step 5 — Test with Postman

1. `POST /api/auth/register` — create an ADMIN user
2. `POST /api/auth/login` — copy the JWT token from the response
3. Set `Authorization: Bearer <token>` in Postman headers
4. `POST /api/transactions` — create some transactions
5. `GET /api/dashboard` — verify aggregated summary

---

### Step 6 - API documentation is available via Swagger UI at:
http://localhost:8080/swagger-ui.html

---

## Running Tests

```bash
mvn test
```

Unit tests cover the full service layer using JUnit 5 + Mockito:

| Test Class | Coverage |
|---|---|
| `AuthServiceImplTest` | Login, registration, duplicate email, password encoding |
| `TransactionServiceImplTest` | Create, read, update, soft delete, deleted record handling, invalid IDs |
| `UserServiceImplTest` | CRUD operations, status update, not found handling |
| `DashboardServiceImplTest` | Net balance calculation, zero balance, negative balance (deficit) |

---

## Design Decisions and Assumptions

**`User` implements `UserDetails` directly**
Rather than wrapping `User` in a separate `UserDetailsImpl`, the entity itself implements the Spring Security contract. This reduces indirection and the number of classes without any functional tradeoff.

**Email as the login identifier**
Finance systems identify users by email rather than a username string. This is a deliberate domain choice, not a default.

**Enums in a dedicated `domain` package**
`Role`, `TransactionType`, and `Category` are domain concepts, not JPA artifacts. Placing them in a separate `domain` package reflects this distinction clearly.

**`TransactionType` and `Category` as enums, not database tables**
For this system, the set of transaction types and categories is fixed and well-defined. Using enums avoids unnecessary joins on every transaction query. If categories needed to be user-defined at runtime, a `categories` table would be the right approach.

**Soft delete on transactions**
Deleting a financial record permanently is inappropriate in a finance system. Setting `deleted = true` preserves the audit trail while hiding the record from all queries. A deleted transaction is treated identically to a non-existent one from the API perspective.

**`VIEWER` role has no current endpoint access**
This is intentional. The role is defined and can be assigned to users. Granting it dashboard read access in future requires only adding `VIEWER` to the relevant `@PreAuthorize` expressions — no structural changes needed.

**`BigDecimal` for all monetary amounts**
`double` and `float` are unsuitable for financial data due to floating point rounding errors. `BigDecimal` with `precision=15, scale=2` supports values up to 999 billion with 2 decimal places.

**Dashboard assembled in the service layer, not the repository**
Derived values like `netBalance` and the monthly trend merge logic belong in the service. The repository is responsible only for data retrieval, not business computation.

**Manual mappers over MapStruct**
For this project size, manual mappers are more readable, easier to debug during a code review, and require no additional annotation processor configuration. MapStruct would be the right choice at larger scale.

**`COALESCE` in aggregation queries**
All `SUM` queries use `COALESCE(..., 0)` to return zero instead of `null` when no records exist. This prevents `NullPointerException` in the service layer without requiring null checks after every query call.

---

## Repository

[https://github.com/MrPopZzz/FinanceDashboardSystem](https://github.com/MrPopZzz/FinanceDashboardSystem)
