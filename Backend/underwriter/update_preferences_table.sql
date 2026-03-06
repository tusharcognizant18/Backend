-- ============================================================
-- UNDERWRITER_PREFERENCES TABLE - CLEAN SETUP
-- Drop old table and create new with only required fields
-- ============================================================

-- Drop existing table
DROP TABLE IF EXISTS underwriter_preferences;

-- Create new table with only required fields
CREATE TABLE underwriter_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    underwriter_id BIGINT NOT NULL UNIQUE,
    auto_approve_threshold INT DEFAULT 30,
    risk_assessment_level VARCHAR(50) DEFAULT 'comprehensive',
    decision_templates VARCHAR(50) DEFAULT 'standard',
    case_assignment_method VARCHAR(50) DEFAULT 'round-robin',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insert default preferences for underwriter 1
INSERT INTO underwriter_preferences (
    underwriter_id,
    auto_approve_threshold,
    risk_assessment_level,
    decision_templates,
    case_assignment_method
) VALUES (
    1,
    30,
    'comprehensive',
    'standard',
    'round-robin'
);

-- Verify
SELECT * FROM underwriter_preferences;

