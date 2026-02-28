-- init.sql
-- MySQL schema for RiskGuard auth service

CREATE DATABASE IF NOT EXISTS riskguard;
USE riskguard;

-- Users table (no OTP columns)
CREATE TABLE IF NOT EXISTS rg_users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(254) NOT NULL,
  password VARCHAR(100) NOT NULL,
  phone VARCHAR(255) NULL,
  role VARCHAR(20) NOT NULL,
  is_enabled BIT(1) NOT NULL,
  dob DATE NULL,
  department VARCHAR(255) NULL,
  experience INT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_rg_users_email UNIQUE (email)
) ENGINE=InnoDB;

-- OTP tokens table (hashed OTP only)
CREATE TABLE IF NOT EXISTS otp_tokens (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  hashed_otp VARCHAR(255) NOT NULL,
  expiry_date DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_otp_tokens_user_id (user_id),
  CONSTRAINT fk_otp_tokens_user FOREIGN KEY (user_id) REFERENCES rg_users(id)
    ON DELETE CASCADE
) ENGINE=InnoDB;

-- Seed users
-- BCrypt for "Password@123": $2a$10$wJkVZc5f0h5Gge2xqX0pE.9oXmemwHj6oQkJ2A5tQbqfQ1u3b5JfC
-- (Any valid BCrypt hash works; you can regenerate with BCryptPasswordEncoder if you want.)
INSERT INTO rg_users (name, email, password, phone, role, is_enabled, dob, department, experience, created_at)
VALUES
  ('Admin', 'admin@riskguard.com', '$2a$10$wJkVZc5f0h5Gge2xqX0pE.9oXmemwHj6oQkJ2A5tQbqfQ1u3b5JfC', NULL, 'ADMIN', b'1', NULL, NULL, NULL, NOW(6)),
  ('Customer', 'customer@riskguard.com', '$2a$10$wJkVZc5f0h5Gge2xqX0pE.9oXmemwHj6oQkJ2A5tQbqfQ1u3b5JfC', NULL, 'CUSTOMER', b'1', '2000-01-01', NULL, NULL, NOW(6))
ON DUPLICATE KEY UPDATE email = email;

