-- Optional manual init (use when MySQL user doesn't have createDatabase privileges)
CREATE DATABASE IF NOT EXISTS policy_service_db;

-- You can also create a dedicated user (recommended) and grant privileges:
-- CREATE USER IF NOT EXISTS 'policy_user'@'localhost' IDENTIFIED BY 'StrongPassword@123';
-- GRANT ALL PRIVILEGES ON policy_service_db.* TO 'policy_user'@'localhost';
-- FLUSH PRIVILEGES;

