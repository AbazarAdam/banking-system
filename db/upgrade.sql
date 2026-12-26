-- Statements for databases created by an older version. New databases only need schema.sql.
-- Back up first, then run only the statements your database is missing:
-- MySQL reports an error if a column already exists.
USE banking_db;

-- Exact money: converts floating point columns to decimals (values are rounded to 4 places).
ALTER TABLE accounts MODIFY COLUMN balance DECIMAL(19, 4) NOT NULL DEFAULT 0;
ALTER TABLE transactions MODIFY COLUMN amount DECIMAL(19, 4) NOT NULL;

-- Roles, locking, freezing, transfer PINs and admin adjustments
ALTER TABLE users MODIFY COLUMN role ENUM('USER', 'ADMIN', 'SUPER_ADMIN') NOT NULL;
ALTER TABLE users ADD COLUMN locked BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE users ADD COLUMN created_by BIGINT;
ALTER TABLE users ADD COLUMN transfer_pin VARCHAR(255);
ALTER TABLE accounts ADD COLUMN frozen BOOLEAN NOT NULL DEFAULT FALSE;

-- Column types that JPA_DDL_AUTO=validate expects
ALTER TABLE accounts MODIFY COLUMN account_type ENUM('SAVINGS', 'CURRENT');
ALTER TABLE transactions MODIFY COLUMN transaction_type VARCHAR(32);
