
-- ==========================================
-- BANK MANAGEMENT SYSTEM
-- DATABASE SCHEMA
-- ==========================================

CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

-- ==========================================
-- 1. CUSTOMERS TABLE
-- ==========================================

CREATE TABLE IF NOT EXISTS customers (
    customer_id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (customer_id),
    UNIQUE KEY uk_customer_email (email),
    UNIQUE KEY uk_customer_phone (phone)
) ENGINE=InnoDB;

-- ==========================================
-- 2. ACCOUNTS TABLE
-- ==========================================

CREATE TABLE IF NOT EXISTS accounts (
    account_id BIGINT NOT NULL AUTO_INCREMENT,
    account_number VARCHAR(255),
    customer_id BIGINT NOT NULL,
    account_type VARCHAR(255),
    balance DECIMAL(38,2),
    status VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (account_id),
    UNIQUE KEY uk_account_number (account_number),
    KEY fk_account_customer (customer_id),

    CONSTRAINT chk_account_balance CHECK (balance >= 0),

    CONSTRAINT fk_account_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
) ENGINE=InnoDB;

-- ==========================================
-- 3. TRANSACTIONS TABLE
-- ==========================================

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id VARCHAR(50) NOT NULL,
    source_account_id BIGINT,
    destination_account_id BIGINT,
    amount DECIMAL(38,2) NOT NULL,
    transaction_type VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    failure_reason VARCHAR(255),
    channel VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP,

    PRIMARY KEY (transaction_id),

    KEY idx_transaction_source (source_account_id),
    KEY idx_transaction_destination (destination_account_id),
    KEY idx_transaction_status (status),
    KEY idx_transaction_created (created_at),
    KEY idx_transaction_status_date_type
        (status, created_at, transaction_type),

    CONSTRAINT chk_transaction_amount CHECK (amount > 0),

    CONSTRAINT chk_different_accounts CHECK (
    source_account_id IS NULL
    OR destination_account_id IS NULL
    OR source_account_id <> destination_account_id
),

    CONSTRAINT fk_transaction_source
        FOREIGN KEY (source_account_id)
        REFERENCES accounts(account_id),

    CONSTRAINT fk_transaction_destination
        FOREIGN KEY (destination_account_id)
        REFERENCES accounts(account_id)
) ENGINE=InnoDB;

-- ==========================================
-- 4. FAILED TRANSACTIONS TABLE
-- ==========================================

CREATE TABLE IF NOT EXISTS failed_transactions (
    failure_id BIGINT NOT NULL AUTO_INCREMENT,
    transaction_id VARCHAR(50) NOT NULL,
    account_id BIGINT,
    failure_category VARCHAR(80) NOT NULL,
    failure_reason VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (failure_id),
    UNIQUE KEY uk_failure_transaction (transaction_id),
    KEY idx_failure_account (account_id),
    KEY idx_failure_category (failure_category),
    KEY idx_failure_created (created_at),
    KEY idx_failure_category_reason
        (failure_category, failure_reason),

    CONSTRAINT fk_failure_account
        FOREIGN KEY (account_id)
        REFERENCES accounts(account_id),

    CONSTRAINT fk_failure_transaction
        FOREIGN KEY (transaction_id)
        REFERENCES transactions(transaction_id)
) ENGINE=InnoDB;

-- ==========================================
-- 5. TRANSACTION AUDIT TABLE
-- ==========================================

CREATE TABLE IF NOT EXISTS transaction_audit (
    audit_id BIGINT NOT NULL AUTO_INCREMENT,
    transaction_id VARCHAR(50) NOT NULL,
    account_id BIGINT,
    action VARCHAR(50) NOT NULL,
    result ENUM(
        'PROCESSING',
        'SUCCESS',
        'FAILED',
        'REJECTED'
    ) NOT NULL,
    reason VARCHAR(255),
    thread_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (audit_id),
    KEY idx_audit_transaction (transaction_id),
    KEY idx_audit_account (account_id),
    KEY idx_audit_created (created_at),

    CONSTRAINT fk_audit_account
        FOREIGN KEY (account_id)
        REFERENCES accounts(account_id),

    CONSTRAINT fk_audit_transaction
        FOREIGN KEY (transaction_id)
        REFERENCES transactions(transaction_id)
) ENGINE=InnoDB;

-- ==========================================
-- 6. USERS TABLE
-- ==========================================

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CUSTOMER') NOT NULL,
    customer_id BIGINT,
    is_active TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (user_id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_user_customer (customer_id),

    CONSTRAINT fk_user_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
) ENGINE=InnoDB;
