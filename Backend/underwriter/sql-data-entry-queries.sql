-- =====================================================
-- UNDERWRITER SERVICE - COMPLETE DATA ENTRY SQL QUERIES
-- =====================================================
-- Execute these queries to insert all sample data
-- Database: riskguard_underwriter

-- =====================================================
-- STEP 1: CLEAR EXISTING DATA (Optional - run if resetting)
-- =====================================================

DELETE FROM underwriting_decisions;
DELETE FROM underwriter_rules;
DELETE FROM underwriter_preferences;
DELETE FROM underwriters;

-- Reset auto-increment values
ALTER TABLE underwriters AUTO_INCREMENT = 1;
ALTER TABLE underwriter_preferences AUTO_INCREMENT = 1;
ALTER TABLE underwriter_rules AUTO_INCREMENT = 1;
ALTER TABLE underwriting_decisions AUTO_INCREMENT = 1;

-- =====================================================
-- STEP 2: INSERT UNDERWRITER DATA
-- =====================================================

INSERT INTO underwriters (id, name, email, phone, department, experience, created_at, updated_at)
VALUES
(1, 'John Underwriter', 'underwriter@riskguard.com', '9876543212', 'Health', 5, NOW(), NOW());

-- Verify: SELECT * FROM underwriters;

-- =====================================================
-- STEP 3: INSERT PREFERENCES
-- =====================================================

INSERT INTO underwriter_preferences (id, underwriter_id, email_notifications, daily_report_email, created_at, updated_at)
VALUES
(1, 1, TRUE, TRUE, NOW(), NOW());

-- Verify: SELECT * FROM underwriter_preferences;

-- =====================================================
-- STEP 4: INSERT UNDERWRITER RULES (3 Rules)
-- =====================================================

-- Rule 1: Health Insurance - Low Risk
INSERT INTO underwriter_rules
(id, underwriter_id, label, product_type, score_min, score_max, decision, premium, rules, age_limit, max_risk_score, auto_approve_threshold, created_at, updated_at)
VALUES
(1, 1, 'Health Insurance - Low Risk', 'health', 0, 35, 'APPROVED', '0.9',
 'Age between 18-65, No critical pre-existing conditions, Clean medical history',
 65, 30, 30, NOW(), NOW());

-- Rule 2: Health Insurance - Medium Risk
INSERT INTO underwriter_rules
(id, underwriter_id, label, product_type, score_min, score_max, decision, premium, rules, age_limit, max_risk_score, auto_approve_threshold, created_at, updated_at)
VALUES
(2, 1, 'Health Insurance - Medium Risk', 'health', 31, 60, 'REVIEW_REQUIRED', '1.0',
 'Some pre-existing conditions, Age between 50-70, Moderate medical history',
 75, 60, 40, NOW(), NOW());

-- Rule 3: Health Insurance - High Risk
INSERT INTO underwriter_rules
(id, underwriter_id, label, product_type, score_min, score_max, decision, premium, rules, age_limit, max_risk_score, auto_approve_threshold, created_at, updated_at)
VALUES
(3, 1, 'Health Insurance - High Risk', 'health', 61, 100, 'DECLINED', '1.5',
 'Multiple health conditions, Age above 70, Serious medical history',
 NULL, 100, NULL, NOW(), NOW());

-- Verify: SELECT * FROM underwriter_rules;

-- =====================================================
-- STEP 5: INSERT UNDERWRITING DECISIONS (3 Decisions)
-- =====================================================

-- Decision 1: APPROVED
INSERT INTO underwriting_decisions
(id, application_id, customer_id, underwriter_id, risk_score, decision, reason, premium_adjustment, decision_date, notes, created_at, updated_at)
VALUES
(1, 1, 1768213414882, 1, 25, 'APPROVED', 'Excellent health profile', 0.8, NOW(), 'Standard underwriting - no issues', NOW(), NOW());

-- Decision 2: REVIEW_REQUIRED
INSERT INTO underwriting_decisions
(id, application_id, customer_id, underwriter_id, risk_score, decision, reason, premium_adjustment, decision_date, notes, created_at, updated_at)
VALUES
(2, 2, 1768213414883, 1, 45, 'REVIEW_REQUIRED', 'Moderate risk detected', 1.0, NOW(), 'Further review needed - borderline case', NOW(), NOW());

-- Decision 3: DECLINED
INSERT INTO underwriting_decisions
(id, application_id, customer_id, underwriter_id, risk_score, decision, reason, premium_adjustment, decision_date, notes, created_at, updated_at)
VALUES
(3, 3, 1768213414884, 1, 75, 'DECLINED', 'High risk profile', 0.0, NOW(), 'Multiple risk factors - application rejected', NOW(), NOW());

-- Verify: SELECT * FROM underwriting_decisions;

-- =====================================================
-- VERIFICATION QUERIES (Run these to check data)
-- =====================================================

-- Check all underwriters
SELECT '=== UNDERWRITERS ===' as section;
SELECT * FROM underwriters;

-- Check all preferences
SELECT '=== PREFERENCES ===' as section;
SELECT * FROM underwriter_preferences;

-- Check all rules
SELECT '=== RULES ===' as section;
SELECT * FROM underwriter_rules;

-- Check all decisions
SELECT '=== DECISIONS ===' as section;
SELECT * FROM underwriting_decisions;

-- Count summary
SELECT
  'DATA SUMMARY' as summary,
  (SELECT COUNT(*) FROM underwriters) as total_underwriters,
  (SELECT COUNT(*) FROM underwriter_preferences) as total_preferences,
  (SELECT COUNT(*) FROM underwriter_rules) as total_rules,
  (SELECT COUNT(*) FROM underwriting_decisions) as total_decisions;

-- =====================================================
-- INDIVIDUAL SQL STATEMENTS (Run one at a time if needed)
-- =====================================================

-- *** UNDERWRITER ***
-- INSERT: Add underwriter
INSERT INTO underwriters (name, email, phone, department, experience, created_at, updated_at)
VALUES ('John Underwriter', 'underwriter@riskguard.com', '9876543212', 'Health', 5, NOW(), NOW());

-- SELECT: Get all underwriters
SELECT * FROM underwriters;

-- SELECT: Get specific underwriter
SELECT * FROM underwriters WHERE id = 1;

-- UPDATE: Update underwriter
UPDATE underwriters SET experience = 6, updated_at = NOW() WHERE id = 1;

-- *** PREFERENCES ***
-- INSERT: Add preferences
INSERT INTO underwriter_preferences (underwriter_id, email_notifications, daily_report_email, created_at, updated_at)
VALUES (1, TRUE, TRUE, NOW(), NOW());

-- SELECT: Get all preferences
SELECT * FROM underwriter_preferences;

-- SELECT: Get specific preferences
SELECT * FROM underwriter_preferences WHERE underwriter_id = 1;

-- UPDATE: Update preferences
UPDATE underwriter_preferences SET email_notifications = FALSE, updated_at = NOW() WHERE underwriter_id = 1;

-- *** RULES ***
-- INSERT: Add rule
INSERT INTO underwriter_rules
(underwriter_id, label, product_type, score_min, score_max, decision, premium, rules, age_limit, max_risk_score, auto_approve_threshold, created_at, updated_at)
VALUES
(1, 'Health Insurance - Low Risk', 'health', 0, 35, 'APPROVED', '0.9',
 'Age between 18-65, No critical pre-existing conditions, Clean medical history',
 65, 30, 30, NOW(), NOW());

-- SELECT: Get all rules
SELECT * FROM underwriter_rules;

-- SELECT: Get rules for specific underwriter
SELECT * FROM underwriter_rules WHERE underwriter_id = 1;

-- SELECT: Get rules by product type
SELECT * FROM underwriter_rules WHERE underwriter_id = 1 AND product_type = 'health';

-- SELECT: Get specific rule
SELECT * FROM underwriter_rules WHERE id = 1;

-- UPDATE: Update rule
UPDATE underwriter_rules
SET label = 'Health Insurance - Low Risk (Updated)',
    premium = '0.85',
    updated_at = NOW()
WHERE id = 1;

-- *** DECISIONS ***
-- INSERT: Add decision
INSERT INTO underwriting_decisions
(application_id, customer_id, underwriter_id, risk_score, decision, reason, premium_adjustment, decision_date, notes, created_at, updated_at)
VALUES
(1, 1768213414882, 1, 25, 'APPROVED', 'Excellent health profile', 0.8, NOW(), 'Standard underwriting - no issues', NOW(), NOW());

-- SELECT: Get all decisions
SELECT * FROM underwriting_decisions;

-- SELECT: Get decisions for specific underwriter
SELECT * FROM underwriting_decisions WHERE underwriter_id = 1;

-- SELECT: Get decisions by application
SELECT * FROM underwriting_decisions WHERE application_id = 1;

-- SELECT: Get decision history (ordered by date DESC)
SELECT * FROM underwriting_decisions WHERE underwriter_id = 1 ORDER BY decision_date DESC;

-- SELECT: Get decisions by decision type
SELECT * FROM underwriting_decisions WHERE decision = 'APPROVED';

-- SELECT: Get approved decisions count
SELECT COUNT(*) as approved_count FROM underwriting_decisions WHERE underwriter_id = 1 AND decision = 'APPROVED';

-- SELECT: Get declined decisions count
SELECT COUNT(*) as declined_count FROM underwriting_decisions WHERE underwriter_id = 1 AND decision = 'DECLINED';

-- SELECT: Get review required count
SELECT COUNT(*) as review_count FROM underwriting_decisions WHERE underwriter_id = 1 AND decision = 'REVIEW_REQUIRED';

-- =====================================================
-- ADVANCED QUERIES (Analytics)
-- =====================================================

-- Dashboard Statistics
SELECT
  COUNT(*) as total_decisions,
  SUM(CASE WHEN decision = 'APPROVED' THEN 1 ELSE 0 END) as approved_count,
  SUM(CASE WHEN decision = 'DECLINED' THEN 1 ELSE 0 END) as declined_count,
  SUM(CASE WHEN decision = 'REVIEW_REQUIRED' THEN 1 ELSE 0 END) as review_count,
  ROUND(AVG(TIMESTAMPDIFF(MINUTE, created_at, decision_date)), 2) as avg_processing_time_minutes
FROM underwriting_decisions
WHERE underwriter_id = 1;

-- Get all data for underwriter 1
SELECT
  u.id as underwriter_id,
  u.name,
  u.email,
  u.department,
  u.experience,
  p.email_notifications,
  p.daily_report_email,
  COUNT(DISTINCT r.id) as total_rules,
  COUNT(DISTINCT d.id) as total_decisions
FROM underwriters u
LEFT JOIN underwriter_preferences p ON u.id = p.underwriter_id
LEFT JOIN underwriter_rules r ON u.id = r.underwriter_id
LEFT JOIN underwriting_decisions d ON u.id = d.underwriter_id
WHERE u.id = 1
GROUP BY u.id;

-- Get decisions with rule details
SELECT
  d.id as decision_id,
  d.application_id,
  d.decision,
  d.reason,
  d.premium_adjustment,
  d.decision_date,
  r.label as rule_applied,
  r.scoreMin,
  r.scoreMax
FROM underwriting_decisions d
LEFT JOIN underwriter_rules r ON d.underwriter_id = r.underwriter_id
WHERE d.underwriter_id = 1
ORDER BY d.decision_date DESC;

-- =====================================================
-- DELETE OPERATIONS (Use with caution)
-- =====================================================

-- Delete specific decision
-- DELETE FROM underwriting_decisions WHERE id = 1;

-- Delete all decisions for an application
-- DELETE FROM underwriting_decisions WHERE application_id = 1;

-- Delete specific rule
-- DELETE FROM underwriter_rules WHERE id = 1;

-- Delete all preferences for underwriter
-- DELETE FROM underwriter_preferences WHERE underwriter_id = 1;

-- Delete specific underwriter (cascades to all related data)
-- DELETE FROM underwriters WHERE id = 1;

-- =====================================================
-- USEFUL INDEXES FOR PERFORMANCE
-- =====================================================

-- These indexes are already created in schema.sql but listed here for reference

CREATE INDEX IF NOT EXISTS idx_underwriter_email ON underwriters(email);
CREATE INDEX IF NOT EXISTS idx_underwriter_department ON underwriters(department);

CREATE INDEX IF NOT EXISTS idx_decision_application ON underwriting_decisions(application_id);
CREATE INDEX IF NOT EXISTS idx_decision_customer ON underwriting_decisions(customer_id);
CREATE INDEX IF NOT EXISTS idx_decision_underwriter ON underwriting_decisions(underwriter_id);
CREATE INDEX IF NOT EXISTS idx_decision_type ON underwriting_decisions(decision);
CREATE INDEX IF NOT EXISTS idx_decision_date ON underwriting_decisions(decision_date);

CREATE INDEX IF NOT EXISTS idx_pref_underwriter ON underwriter_preferences(underwriter_id);

CREATE INDEX IF NOT EXISTS idx_rule_underwriter ON underwriter_rules(underwriter_id);
CREATE INDEX IF NOT EXISTS idx_rule_product ON underwriter_rules(product_type);
CREATE INDEX IF NOT EXISTS idx_rule_decision ON underwriter_rules(decision);
CREATE INDEX IF NOT EXISTS idx_rule_score_range ON underwriter_rules(score_min, score_max);

CREATE INDEX IF NOT EXISTS idx_underwriter_product ON underwriter_rules(underwriter_id, product_type);
CREATE INDEX IF NOT EXISTS idx_decision_underwriter_date ON underwriting_decisions(underwriter_id, decision_date);

