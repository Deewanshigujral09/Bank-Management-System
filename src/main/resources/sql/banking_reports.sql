USE banking_db;

-- REPORT 1: TOP 10 ACCOUNTS BY TRANSACTION VOLUME
SELECT
    a.account_id,
    a.account_number,
    a.account_type,
    COUNT(t.transaction_id) AS transaction_volume,
    COALESCE(SUM(t.amount), 0) AS total_transaction_amount
FROM accounts a
JOIN (
    SELECT transaction_id, source_account_id AS account_id, amount
    FROM transactions
    WHERE source_account_id IS NOT NULL

    UNION ALL

    SELECT transaction_id, destination_account_id AS account_id, amount
    FROM transactions
    WHERE destination_account_id IS NOT NULL
) t ON a.account_id = t.account_id
GROUP BY a.account_id, a.account_number, a.account_type
ORDER BY transaction_volume DESC
LIMIT 10;


-- REPORT 2: FAILED TRANSACTIONS GROUPED BY REASON
SELECT
    failure_category,
    failure_reason,
    COUNT(*) AS total_failed_transactions
FROM failed_transactions
GROUP BY failure_category, failure_reason
ORDER BY total_failed_transactions DESC;


-- REPORT 3: DAILY TRANSACTION AMOUNT BY TYPE
SELECT
    DATE(created_at) AS transaction_date,
    transaction_type,
    COUNT(*) AS total_transactions,
    SUM(amount) AS total_amount
FROM transactions
WHERE status = 'SUCCESS'
GROUP BY DATE(created_at), transaction_type
ORDER BY transaction_date DESC, transaction_type;


-- REPORT 4: ACCOUNTS WITH MORE THAN 5 TRANSACTIONS
SET @minimum_transactions = 5;

SELECT
    a.account_id,
    a.account_number,
    a.account_type,
    COUNT(t.transaction_id) AS transaction_count
FROM accounts a
JOIN (
    SELECT transaction_id, source_account_id AS account_id
    FROM transactions
    WHERE source_account_id IS NOT NULL

    UNION ALL

    SELECT transaction_id, destination_account_id AS account_id
    FROM transactions
    WHERE destination_account_id IS NOT NULL
) t ON a.account_id = t.account_id
GROUP BY a.account_id, a.account_number, a.account_type
HAVING COUNT(t.transaction_id) > @minimum_transactions
ORDER BY transaction_count DESC;


-- REPORT 5: COMPLETE TRANSACTION HISTORY FOR A CUSTOMER
SET @customer_id = 1;

SELECT
    c.customer_id,
    c.full_name,
    t.transaction_id,
    t.transaction_type,
    t.amount,
    t.status,
    t.failure_reason,
    source.account_number AS source_account,
    destination.account_number AS destination_account,
    t.created_at,
    t.processed_at
FROM customers c
JOIN transactions t
    ON EXISTS (
        SELECT 1
        FROM accounts a
        WHERE a.customer_id = c.customer_id
          AND (
              a.account_id = t.source_account_id
              OR a.account_id = t.destination_account_id
          )
    )
LEFT JOIN accounts source
    ON t.source_account_id = source.account_id
LEFT JOIN accounts destination
    ON t.destination_account_id = destination.account_id
WHERE c.customer_id = @customer_id
ORDER BY t.created_at DESC;