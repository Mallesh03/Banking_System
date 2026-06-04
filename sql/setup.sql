-- SQL setup script for JDBC Banking System
-- Database and required tables are assumed to exist as per assignment.

CREATE DATABASE IF NOT EXISTS bankingdb;
USE bankingdb;

-- Optional: verify existing tables
SHOW TABLES;

-- Optional sample data for testing
-- Remove these inserts if data already exists.
INSERT INTO customers (name, email, phone, balance)
VALUES
('Aarav Sharma', 'aarav@example.com', '9876543210', 5000),
('Isha Verma', 'isha@example.com', '9876543211', 7000),
('Rohan Mehta', 'rohan@example.com', '9876543212', 3000);

-- View inserted customers
SELECT * FROM customers;
