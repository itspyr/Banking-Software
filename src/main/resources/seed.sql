-- Demo data. WARNING: wipes all banking data and resets IDs.
-- Run AFTER schema.sql, in pgAdmin on banking_app.
-- Also drop account_notes and activity_logs in MongoDB Compass for a clean start.
--
-- Logins:
--   Employee: joseph@bank.com   / Employee123!
--   Customer: revature@test.com / Password123!

TRUNCATE transactions, accounts, customers, employees RESTART IDENTITY CASCADE;

INSERT INTO employees (first_name, last_name, email, password_hash) VALUES
    ('Joseph', 'Employee', 'joseph@bank.com', '$2a$12$b.HVBrur8fPLN2oCyJU1Hey5z/nKJCkKKaXpvdmCzPoBUerupUyru');

INSERT INTO customers (first_name, last_name, email, password_hash, phone) VALUES
    ('Revature', 'Customer', 'revature@test.com', '$2a$12$lsXQxgxZ3X6PXJW/bkFtt.ztoeD5DYD1Y91D.q9MIlgFH3aHjtGBO', '9105550101');

INSERT INTO accounts (account_balance, status, account_type, customer_id) VALUES
                                                                              (500.00, 'ACTIVE', 'CHECKING', 1),
                                                                              (1200.00, 'ACTIVE', 'SAVINGS', 1);

INSERT INTO transactions (account_id, type, amount, balance_after) VALUES
                                                                       (1, 'DEPOSIT', 500.00, 500.00),
                                                                       (2, 'DEPOSIT', 1200.00, 1200.00);