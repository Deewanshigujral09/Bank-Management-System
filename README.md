# Bank Management System

A full-stack banking management demo with a React customer/admin interface, a
Spring Boot REST API, and a MySQL database.

## Features

- Admin and customer roles with stateless HTTP Basic authentication.
- Customer and account management. Each account has a unique bank account
  number; a customer may own multiple accounts.
- Deposits, withdrawals, and account-to-account transfers.
- Transfers debit the sender and credit the recipient atomically. Account row
  locks help prevent conflicting concurrent balance changes, and transaction
  IDs prevent duplicate processing.
- Customer and admin transaction histories, including sender and recipient
  names and account numbers.
- On-demand reports, failed-transaction records, and an audit trail.

This project is intended for learning and local development. It does not connect
to real payment networks and should not be used to hold real customer funds or
data.

## Technology

- Java 21, Spring Boot 4, Spring MVC, Spring Security, Spring Data JPA
- MySQL 8
- React, Vite, Axios
- Maven Wrapper (`mvnw.cmd`) and npm

## Requirements

- JDK 21
- MySQL 8 with the command-line client (`mysql`) available on `PATH`
- Node.js 20.19+ or 22.12+
- PowerShell on Windows (commands below use PowerShell syntax)

## Project layout

```text
frontend/                         React/Vite app
src/main/java/...                 Spring Boot API and banking logic
src/main/resources/application.properties
src/main/resources/sql/schema.sql Database schema
src/main/resources/sql/seed_data.sql Optional sample customers/accounts
src/test/java/...                 Unit and database-backed tests
docs/                              Architecture and data-model notes
```

## Set up MySQL

Start MySQL, then run the schema script from the repository root. Replace
`YOUR_MYSQL_USERNAME` with your local MySQL username; MySQL will prompt for its
password.

```powershell
Get-Content .\src\main\resources\sql\schema.sql | mysql -u YOUR_MYSQL_USERNAME -p
```

The schema creates the `banking_db` database and its tables. Hibernate is
configured not to create tables automatically.

Optional: insert sample customers and accounts into the database:

```powershell
Get-Content .\src\main\resources\sql\seed_data.sql | mysql -u YOUR_MYSQL_USERNAME -p
```

The sample data does not create user logins. Use an admin login to create
customer logins from the application.

## Run the application locally

Run the backend and frontend in separate PowerShell terminals.

### 1. Start the backend

From the repository root, set the database connection and initial admin
credentials in the same terminal where you start Spring Boot:

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3306/banking_db"
$env:SPRING_DATASOURCE_USERNAME = "YOUR_MYSQL_USERNAME"
$env:SPRING_DATASOURCE_PASSWORD = "YOUR_MYSQL_PASSWORD"
$env:BANK_ADMIN_USERNAME = "admin"
$env:BANK_ADMIN_PASSWORD = "Choose-a-strong-password"
.\mvnw.cmd spring-boot:run
```

The API listens at `http://localhost:8080`. On startup, an admin user is
created if both `BANK_ADMIN_USERNAME` and `BANK_ADMIN_PASSWORD` are set and that
username does not already exist. Existing users are not overwritten. Keep
credentials out of source control; the environment variables above apply only
to the current PowerShell session.

### 2. Start the frontend

In a second terminal:

```powershell
Set-Location .\frontend
npm ci
npm run dev
```

Open the URL Vite prints (normally `http://localhost:5173`) and sign in with the
admin credentials configured above. The frontend uses
`http://localhost:8080` by default. To use a different API URL, set
`VITE_API_BASE_URL` before starting Vite:

```powershell
$env:VITE_API_BASE_URL = "http://localhost:8080"
npm run dev
```

After signing in as admin, create customers with login credentials, then open
accounts for them. Customer users can sign in with the credentials assigned by
the admin.

## Useful commands

Run these from the indicated directory.

### Backend (repository root)

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd -Dtest=TransactionDisplayTest test
.\mvnw.cmd test
.\mvnw.cmd clean package
java -jar .\target\banking-system-0.0.1-SNAPSHOT.jar
```

The full backend test suite includes database-backed tests. Configure a
development/test database first; some tests can write test records.

### Frontend (`frontend` directory)

```powershell
npm ci
npm run dev
npm run lint
npm run build
npm run preview
```

Run `npm run build` before `npm run preview` to preview the latest production
bundle.

## API overview

All API routes use the `http://localhost:8080` base URL by default. Login is
handled by `POST /api/auth/login`; other routes require authentication.

- Customer account: `GET /api/accounts/my`
- Account operations: `/api/accounts/**` (ownership is checked for customers)
- Account transaction history: `GET /api/transactions/account/{accountId}`
- Admin transaction, customer, and account management: `/api/transactions/**`,
  `/api/customers/**`, and admin account routes
- Admin reports: `/api/reports/**`
- Admin failed transactions and audit history: `/api/failed-transactions` and
  `/api/audit`

## Configuration and security notes

- The backend reads standard Spring datasource environment variables:
  `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and
  `SPRING_DATASOURCE_PASSWORD`.
- Admin initialization uses `BANK_ADMIN_USERNAME` and `BANK_ADMIN_PASSWORD`.
- The frontend API base URL can be changed with `VITE_API_BASE_URL`.
- Do not commit passwords, tokens, or production database credentials. Use
  strong local credentials and restrict access to the development database.
- CORS is configured for the local Vite origin (`http://localhost:5173`).

## Further documentation

- [Architecture](docs/ARCHITECTURE.md)
- [ER diagram](docs/ER_DIAGRAM.md)
- [Analysis notes](docs/EXPLAIN_ANALYSIS.md)
