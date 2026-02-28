-- Sample Data for RiskGuard Underwriter Service
-- Single underwriter setup matching frontend db.json structure

-- Delete existing data (if any) - in correct order to respect FK constraints
DELETE FROM underwriting_decisions;
DELETE FROM underwriter_rules;
DELETE FROM underwriter_preferences;
DELETE FROM underwriters;

-- Reset auto-increment
ALTER TABLE underwriters AUTO_INCREMENT = 1;
ALTER TABLE underwriting_decisions AUTO_INCREMENT = 1;
ALTER TABLE underwriter_preferences AUTO_INCREMENT = 1;
ALTER TABLE underwriter_rules AUTO_INCREMENT = 1;

-- Insert Single Underwriter (John Underwriter) - ID: 1
INSERT INTO underwriters (id, name, email, phone, department, experience, created_at, updated_at)
VALUES
  (1, 'John Underwriter', 'underwriter@riskguard.com', '9876543212', 'Health', 5, NOW(), NOW());

-- Insert Underwriter Preferences (ID: 1)
INSERT INTO underwriter_preferences (id, underwriter_id, email_notifications, daily_report_email, created_at, updated_at)
VALUES
  (1, 1, TRUE, TRUE, NOW(), NOW());

-- Insert Underwriter Rules (IDs: 1, 2)
INSERT INTO underwriter_rules (id, underwriter_id, label, product_type, score_min, score_max, decision, premium, rules, age_limit, max_risk_score, auto_approve_threshold, created_at, updated_at)
VALUES
  (1, 1, 'Health Insurance - Low Risk', 'health', 0, 35, 'APPROVED', '0.9',
   'Age between 18-65, No critical pre-existing conditions, Clean medical history',
   65, 30, 30, NOW(), NOW()),

  (2, 1, 'Health Insurance - Medium Risk', 'health', 31, 60, 'REVIEW_REQUIRED', '1.0',
   'Some pre-existing conditions, Age between 50-70, Moderate medical history',
   75, 60, 40, NOW(), NOW());

-- Insert Sample Underwriting Decision (ID: 1)
INSERT INTO underwriting_decisions (id, application_id, customer_id, underwriter_id, risk_score, decision, reason, premium_adjustment, decision_date, notes, created_at, updated_at)
VALUES
  (1, 1, 1768213414882, 1, 25, 'APPROVED', 'Excellent health profile', 0.8, NOW(), 'Standard underwriting - no issues', NOW(), NOW());

