-- Run this ONCE in MySQL to drop the old customers table with name/email/password columns.
-- After running this, restart the Customer service — Hibernate (ddl-auto=update) will recreate the table
-- with the new schema (id, phone, dob, address, city, state, zip_code, created_at).

USE customerdb;
DROP TABLE IF EXISTS customers;

