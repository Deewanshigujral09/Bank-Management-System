
# Banking Management System – ER Diagram

## 1. Database Overview

The banking system uses MySQL to store customer information,
bank accounts, transactions, failed transactions and audit records.

The database contains five main entities:

1. Customers
2. Accounts
3. Transactions
4. Failed Transactions
5. Transaction Audit

## 2. Entity Relationship Diagram

```mermaid
erDiagram
    CUSTOMERS ||--o{ ACCOUNTS : owns
    ACCOUNTS ||--o{ TRANSACTIONS : source_account
    ACCOUNTS ||--o{ TRANSACTIONS : destination_account
    TRANSACTIONS ||--o| FAILED_TRANSACTIONS : has_failure
    TRANSACTIONS ||--o{ TRANSACTION_AUDIT : generates
    ACCOUNTS ||--o{ TRANSACTION_AUDIT : recorded_for

    CUSTOMERS {
        BIGINT customer_id PK
        VARCHAR full_name
        VARCHAR email
        VARCHAR phone
        VARCHAR address
        DATETIME created_at
    }

    ACCOUNTS {
        BIGINT account_id PK
        VARCHAR account_number
        BIGINT customer_id FK
        VARCHAR account_type
        DECIMAL balance
        VARCHAR status
    }

    TRANSACTIONS {
        VARCHAR transaction_id PK
        BIGINT source_account_id FK
        BIGINT destination_account_id FK
        DECIMAL amount
        VARCHAR transaction_type
        VARCHAR status
        VARCHAR failure_reason
        VARCHAR channel
        DATETIME created_at
        DATETIME processed_at
    }

    FAILED_TRANSACTIONS {
        BIGINT failure_id PK
        VARCHAR transaction_id FK
        BIGINT account_id FK
        VARCHAR failure_category
        VARCHAR failure_reason
        DATETIME created_at
    }

    TRANSACTION_AUDIT {
        BIGINT audit_id PK
        VARCHAR transaction_id
        BIGINT account_id
        VARCHAR action
        ENUM result
        VARCHAR reason
        VARCHAR thread_name
        TIMESTAMP created_at
    }
```

## 3. Entity Descriptions

### Customers
Stores personal information about bank customers.

### Accounts
Stores bank account details, including account number,
account type, balance and account status.

### Transactions
Stores deposit, withdrawal and transfer information.
Each transaction has a unique transaction ID.

### Failed Transactions
Stores information about unsuccessful transactions,
including failure category and failure reason.

### Transaction Audit
Maintains an audit trail of banking operations.
It records the transaction ID, account ID, action,
result, reason, thread name and timestamp.

## 4. Relationships

1. One customer can own multiple bank accounts.
2. One account can be the source of multiple transactions.
3. One account can receive multiple transactions.
4. A transaction can have a corresponding failed transaction record.
5. A transaction can generate multiple audit records.
6. An account can have multiple audit records.

## 5. Keys

### Primary Keys
- customers: customer_id
- accounts: account_id
- transactions: transaction_id
- failed_transactions: failure_id
- transaction_audit: audit_id

### Foreign Key Relationships
The diagram shows the intended logical relationships.
Actual database foreign-key constraints should be verified
against the MySQL schema.

## 6. Conclusion

