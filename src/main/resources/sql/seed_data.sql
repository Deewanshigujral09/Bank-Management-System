
-- ==========================================
-- BANK MANAGEMENT SYSTEM
-- SAMPLE SEED DATA
-- ==========================================

USE banking_db;

-- 1. INSERT SAMPLE CUSTOMERS (SAFE TO RUN AGAIN)

INSERT INTO customers (full_name, email, phone, address)
SELECT 'Rahul Sharma', 'rahul.seed@example.com',
       '9876500001', 'Ludhiana, Punjab'
WHERE NOT EXISTS (
    SELECT 1 FROM customers
    WHERE email = 'rahul.seed@example.com'
);

INSERT INTO customers (full_name, email, phone, address)
SELECT 'Priya Verma', 'priya.seed@example.com',
       '9876500002', 'Chandigarh, Punjab'
WHERE NOT EXISTS (
    SELECT 1 FROM customers
    WHERE email = 'priya.seed@example.com'
);

INSERT INTO customers (full_name, email, phone, address)
SELECT 'Aman Singh', 'aman.seed@example.com',
       '9876500003', 'Mohali, Punjab'
WHERE NOT EXISTS (
    SELECT 1 FROM customers
    WHERE email = 'aman.seed@example.com'
);

-- 2. INSERT SAMPLE ACCOUNTS

INSERT INTO accounts
    (account_number, customer_id, account_type, balance, status)
SELECT 'SEED100001', customer_id, 'SAVINGS', 25000.00, 'ACTIVE'
FROM customers
WHERE email = 'rahul.seed@example.com'
AND NOT EXISTS (
    SELECT 1 FROM accounts WHERE account_number = 'SEED100001'
);

INSERT INTO accounts
    (account_number, customer_id, account_type, balance, status)
SELECT 'SEED100002', customer_id, 'SAVINGS', 40000.00, 'ACTIVE'
FROM customers
WHERE email = 'priya.seed@example.com'
AND NOT EXISTS (
    SELECT 1 FROM accounts WHERE account_number = 'SEED100002'
);

INSERT INTO accounts
    (account_number, customer_id, account_type, balance, status)
SELECT 'SEED100003', customer_id, 'CURRENT', 50000.00, 'ACTIVE'
FROM customers
WHERE email = 'aman.seed@example.com'
AND NOT EXISTS (
    SELECT 1 FROM accounts WHERE account_number = 'SEED100003'
);

-- 3. VERIFY CUSTOMERS

SELECT * FROM customers
WHERE email IN (
    'rahul.seed@example.com',
    'priya.seed@example.com',
    'aman.seed@example.com'
);

-- 4. VERIFY ACCOUNTS

SELECT
    a.account_id,
    a.account_number,
    c.full_name,
    a.account_type,
    a.balance,
    a.status
FROM accounts a
JOIN customers c ON a.customer_id = c.customer_id
WHERE a.account_number IN (
    'SEED100001',
    'SEED100002',
    'SEED100003'
);
