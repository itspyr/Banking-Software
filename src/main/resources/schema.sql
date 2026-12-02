CREATE TABLE customers (
    customer_id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(20)
);

CREATE TABLE employees (
    employee_id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL
);


CREATE TABLE accounts (
    account_number SERIAL PRIMARY KEY,
    account_balance NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK ( account_balance >= 0 ),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK ( status IN ('ACTIVE', 'FROZEN', 'CLOSED') ),
    account_type VARCHAR(50) NOT NULL CHECK (account_type IN ('CHECKING', 'SAVINGS')),
    customer_id INT NOT NULL REFERENCES customers
);

CREATE TABLE transactions (
    transaction_id SERIAL PRIMARY KEY,
    account_id INT NOT NULL REFERENCES accounts(account_number),
    type VARCHAR(50) NOT NULL CHECK (type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT')),
    amount NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    balance_after NUMERIC(12, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL  DEFAULT  NOW(),
    initiated_by_employee_id INT REFERENCES employees(employee_id)
);
CREATE INDEX idx_transactions_account_date ON transactions (account_id, created_at DESC);
CREATE INDEX idx_accounts_customer ON accounts (customer_id);