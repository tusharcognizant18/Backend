-- MySQL Schema for RiskGuard Underwriter Service
-- Database: riskguard_underwriter

-- Create Underwriters Table
CREATE TABLE IF NOT EXISTS underwriters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(20),
    department VARCHAR(100),
    experience INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_department (department)
);

-- Create Underwriting Decisions Table
CREATE TABLE IF NOT EXISTS underwriting_decisions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    underwriter_id BIGINT NOT NULL,
    risk_score INT,
    decision VARCHAR(50) NOT NULL,
    reason VARCHAR(500),
    premium_adjustment DOUBLE,
    decision_date TIMESTAMP NOT NULL,
    notes LONGTEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (underwriter_id) REFERENCES underwriters(id) ON DELETE CASCADE,
    INDEX idx_application_id (application_id),
    INDEX idx_customer_id (customer_id),
    INDEX idx_underwriter_id (underwriter_id),
    INDEX idx_decision (decision),
    INDEX idx_decision_date (decision_date)
);

-- Create Underwriter Preferences Table
CREATE TABLE IF NOT EXISTS underwriter_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    underwriter_id BIGINT NOT NULL UNIQUE,
    email_notifications BOOLEAN NOT NULL DEFAULT TRUE,
    daily_report_email BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (underwriter_id) REFERENCES underwriters(id) ON DELETE CASCADE,
    INDEX idx_underwriter_id (underwriter_id)
);

-- Create Underwriter Rules Table
CREATE TABLE IF NOT EXISTS underwriter_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    underwriter_id BIGINT NOT NULL,
    label VARCHAR(200) NOT NULL,
    product_type VARCHAR(100) NOT NULL,
    score_min INT NOT NULL,
    score_max INT NOT NULL,
    decision VARCHAR(50) NOT NULL,
    premium VARCHAR(50) NOT NULL,
    rules LONGTEXT,
    age_limit INT,
    max_risk_score INT,
    auto_approve_threshold INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (underwriter_id) REFERENCES underwriters(id) ON DELETE CASCADE,
    INDEX idx_underwriter_id (underwriter_id),
    INDEX idx_product_type (product_type),
    INDEX idx_decision (decision),
    INDEX idx_score_range (score_min, score_max)
);

-- Create indexes for common queries
CREATE INDEX idx_underwriter_product ON underwriter_rules(underwriter_id, product_type);
CREATE INDEX idx_decision_underwriter_date ON underwriting_decisions(underwriter_id, decision_date);

