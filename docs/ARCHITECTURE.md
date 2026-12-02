
# Banking Management System – Architecture

## 1. Architecture Overview

The project follows a layered architecture using Spring Boot.

The React frontend communicates with the backend through REST APIs.

## 2. Architecture Diagram

```mermaid
flowchart TB
    U[Bank Customer / Admin]

    subgraph Frontend["Frontend Layer - Planned"]
        R[React + Vite Application]
    end

    subgraph Backend["Spring Boot Backend"]
        C[Controller Layer]
        S[Service Layer]
        RE[Repository Layer]
    end

    subgraph Database["Database Layer"]
        DB[(MySQL Database)]

        T[Transactions]
        A[Accounts]
        CU[Customers]
        F[Failed Transactions]
        AU[Transaction Audit]
    end

    U --> R
    R -->|HTTP REST Requests| C
    C --> S
    S --> RE
    RE --> DB

    DB --- T
    DB --- A
    DB --- CU
    DB --- F
    DB --- AU
```

## 3. Layer Responsibilities

### Frontend Layer
- React and Vite application for administrator and customer workflows.
- Uses the Spring REST API for customer, account, and transaction management.
- Administrators can manage customers and accounts and view reports.
- Customers can view their accounts and perform authorized transactions.

### Controller Layer
- Receives HTTP requests.
- Validates incoming request data.
- Sends requests to the service layer.

### Service Layer
- Contains banking business logic.
- Handles deposits, withdrawals and transfers.
- Checks account balances.
- Manages transaction processing and concurrency.

### Repository Layer
- Communicates with MySQL through Spring Data JPA.
- Performs database operations.

### Database Layer
- Stores customers, accounts and transactions.
- Stores failed transaction records and audit information.

## 4. Technology Stack

- Frontend: React, Vite, Axios
- Backend: Java 21, Spring Boot
- Database: MySQL 8.0
- ORM: Hibernate / Spring Data JPA
- Build Tool: Maven
- API Testing: Thunder Client

