
# Database Indexing and Query Optimization

## 1. Existing Database Indexes

The following indexes were verified in MySQL:

- Customers: PRIMARY, email, phone
- Accounts: PRIMARY, account_number, fk_account_customer
- Transactions: PRIMARY, idx_transaction_source, idx_transaction_destination, idx_transaction_status, idx_transaction_created
- Failed Transactions: PRIMARY, transaction_id, fk_failure_account, idx_failure_category, idx_failure_created

## 2. Additional Composite Indexes

Two composite indexes were created:

```sql
CREATE INDEX idx_failure_category_reason
ON failed_transactions (failure_category, failure_reason);

CREATE INDEX idx_transaction_status_date_type
ON transactions (status, created_at, transaction_type);
```

These indexes support queries involving failure categories and daily transaction reports.

## 3. EXPLAIN Analysis

### Query 1: Failed Transactions by Reason

Selected index: `idx_failure_category_reason`

Access type: `index`

Estimated rows: 7

Observation: MySQL uses the composite index to scan the indexed columns for grouping.

### Query 2: Daily Transaction Amount by Type

Selected index: `idx_transaction_status`

Access type: `ref`

Estimated rows: 9

Observation: MySQL considered both the single-column and composite status indexes but selected the single-column index.

### Query 3: Customer Transaction History

Access type:
- Customers: `const`
- Transactions: `ALL`
- Accounts: `ref`

Selected indexes:
- Customers: PRIMARY
- Accounts: fk_account_customer
- Transactions: No index selected

Observation: MySQL scans the transactions table because the join condition uses an OR between source and destination account IDs. This may become a performance bottleneck as transaction volume grows.

## 4. Conclusion

Database indexing was implemented to improve query performance.

EXPLAIN was used to inspect the execution plans of three important queries. The results show that indexes are being used in the reporting queries, while customer transaction history has an opportunity for further optimization.

The current database contains a small test dataset, so actual performance improvements should be measured using a larger dataset.


## 5. Customer Transaction History Optimization

### Problem

The original customer transaction history query used an OR condition between source_account_id and destination_account_id.

EXPLAIN showed that MySQL performed a full table scan (ALL) on the transactions table.

### Solution

The query was rewritten using UNION ALL to separate outgoing and incoming transactions.

```sql
SELECT
    t.transaction_id,
    t.transaction_type,
    t.amount,
    t.status,
    t.created_at
FROM transactions t
JOIN accounts a
    ON a.account_id = t.source_account_id
WHERE a.customer_id = 1

UNION ALL

SELECT
    t.transaction_id,
    t.transaction_type,
    t.amount,
    t.status,
    t.created_at
FROM transactions t
JOIN accounts a
    ON a.account_id = t.destination_account_id
WHERE a.customer_id = 1;
```

### Result

- Outgoing transactions use idx_transaction_source.
- Incoming transactions use idx_transaction_destination.
- Both queries use fk_account_customer.
- Transactions access type changed from ALL to ref.

Conclusion: The optimized query has a more index-friendly execution plan.
