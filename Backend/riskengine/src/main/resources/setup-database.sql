-- =====================================================
-- RiskGuard Risk Service - Database Setup Script
-- =====================================================
-- Run this script in MySQL to create the database and user
-- This is the RECOMMENDED approach for development

-- Step 1: Create the database
CREATE DATABASE IF NOT EXISTS riskguard_risk
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- Step 2: Create a dedicated user for the application
-- (More secure than using root)
CREATE USER IF NOT EXISTS 'riskguard'@'localhost' IDENTIFIED BY 'riskguard123';

-- Step 3: Grant all privileges on the database
GRANT ALL PRIVILEGES ON riskguard_risk.* TO 'riskguard'@'localhost';

-- Step 4: Apply the changes
FLUSH PRIVILEGES;

-- Verify the setup
USE riskguard_risk;
SELECT 'Database riskguard_risk is ready!' as Status;

-- Display user info
SELECT user, host FROM mysql.user WHERE user = 'riskguard';

-- =====================================================
-- AFTER RUNNING THIS SCRIPT:
-- Update your application.properties with:
--
-- spring.datasource.username=riskguard
-- spring.datasource.password=riskguard123
-- =====================================================

