# Risk Assessment Service - SQL Queries for Data Entry

## Database Setup

```sql
-- Create Database
CREATE DATABASE IF NOT EXISTS riskguard_risk;
USE riskguard_risk;
```

---

## 1. Insert Risk Rules (Initial Setup)

### Health Insurance Risk Rules
```sql
-- Health Insurance - Low Risk (0-25)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('HEALTH', 'Health Insurance - Low Risk', 0, 25, 'APPROVED', '0.8', 75, 100, 25, NOW());

-- Health Insurance - Moderate Risk (26-50)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('HEALTH', 'Health Insurance - Moderate Risk', 26, 50, 'APPROVED', '1.0', 75, 100, 50, NOW());

-- Health Insurance - Elevated Risk (51-75)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('HEALTH', 'Health Insurance - Elevated Risk', 51, 75, 'REVIEW_REQUIRED', '1.25', 65, 100, 50, NOW());

-- Health Insurance - High Risk (76-100)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('HEALTH', 'Health Insurance - High Risk', 76, 100, 'DECLINED', '1.5', 60, 100, 50, NOW());
```

### Motor Insurance Risk Rules
```sql
-- Motor Insurance - Low Risk (0-25)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('MOTOR', 'Motor Insurance - Low Risk', 0, 25, 'APPROVED', '0.85', 75, 100, 25, NOW());

-- Motor Insurance - Moderate Risk (26-50)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('MOTOR', 'Motor Insurance - Moderate Risk', 26, 50, 'APPROVED', '1.1', 75, 100, 50, NOW());

-- Motor Insurance - Elevated Risk (51-75)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('MOTOR', 'Motor Insurance - Elevated Risk', 51, 75, 'REVIEW_REQUIRED', '1.35', 70, 100, 50, NOW());

-- Motor Insurance - High Risk (76-100)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('MOTOR', 'Motor Insurance - High Risk', 76, 100, 'DECLINED', '1.65', 65, 100, 50, NOW());
```

### Life Insurance Risk Rules
```sql
-- Life Insurance - Low Risk (0-25)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('LIFE', 'Life Insurance - Low Risk', 0, 25, 'APPROVED', '0.75', 75, 100, 25, NOW());

-- Life Insurance - Moderate Risk (26-50)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('LIFE', 'Life Insurance - Moderate Risk', 26, 50, 'APPROVED', '0.95', 75, 100, 50, NOW());

-- Life Insurance - Elevated Risk (51-75)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('LIFE', 'Life Insurance - Elevated Risk', 51, 75, 'REVIEW_REQUIRED', '1.2', 70, 100, 50, NOW());

-- Life Insurance - High Risk (76-100)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('LIFE', 'Life Insurance - High Risk', 76, 100, 'DECLINED', '1.5', 65, 100, 50, NOW());
```

### General Insurance Risk Rules
```sql
-- General Insurance - Low Risk (0-25)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('GENERAL', 'General Insurance - Low Risk', 0, 25, 'APPROVED', '0.8', 75, 100, 25, NOW());

-- General Insurance - Moderate Risk (26-50)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('GENERAL', 'General Insurance - Moderate Risk', 26, 50, 'APPROVED', '1.0', 75, 100, 50, NOW());

-- General Insurance - Elevated Risk (51-75)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('GENERAL', 'General Insurance - Elevated Risk', 51, 75, 'REVIEW_REQUIRED', '1.3', 70, 100, 50, NOW());

-- General Insurance - High Risk (76-100)
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES ('GENERAL', 'General Insurance - High Risk', 76, 100, 'DECLINED', '1.6', 65, 100, 50, NOW());
```

---

## 2. Insert Sample Risk Assessments

### Health Insurance Assessment - Low Risk
```sql
INSERT INTO risk_assessments (
    application_id, customer_id, risk_score, risk_level, assessment_type, 
    result, reason, assessment_date, assessed_by, status, 
    risk_components, rules_applied, exclusions, coverage_limits, created_at
)
VALUES (
    1, 1768213414882, 22, 'LOW', 'HEALTH',
    'APPROVED', 'Low risk profile. Approved with standard coverage.', NOW(), 'AUTOMATED_SYSTEM', 'COMPLETED',
    JSON_OBJECT(
        'ageRisk', 15,
        'bmiRisk', 20,
        'bmiStatus', 'overweight',
        'preExistingConditionsRisk', 10,
        'conditionCount', 0,
        'lifestyleRisk', 5,
        'tobaccoUse', false,
        'medicalHistoryRisk', 0,
        'comorbidityMultiplier', 1
    ),
    JSON_ARRAY('LOW_RISK'),
    JSON_ARRAY(),
    JSON_OBJECT('coverage', 'STANDARD', 'premiumFactor', 0.8),
    NOW()
);

-- Health Insurance Assessment - Moderate Risk
INSERT INTO risk_assessments (
    application_id, customer_id, risk_score, risk_level, assessment_type, 
    result, reason, assessment_date, assessed_by, status, 
    risk_components, rules_applied, exclusions, coverage_limits, created_at
)
VALUES (
    2, 1768213414883, 38, 'MODERATE', 'HEALTH',
    'APPROVED', 'Moderate risk profile. Approved with adjusted premium.', NOW(), 'AUTOMATED_SYSTEM', 'COMPLETED',
    JSON_OBJECT(
        'ageRisk', 25,
        'bmiRisk', 30,
        'bmiStatus', 'obese',
        'preExistingConditionsRisk', 25,
        'conditionCount', 1,
        'lifestyleRisk', 15,
        'tobaccoUse', false,
        'medicalHistoryRisk', 10,
        'comorbidityMultiplier', 1.1
    ),
    JSON_ARRAY('MODERATE_RISK'),
    JSON_ARRAY(),
    JSON_OBJECT('coverage', 'STANDARD', 'premiumFactor', 1.0),
    NOW()
);

-- Health Insurance Assessment - Elevated Risk
INSERT INTO risk_assessments (
    application_id, customer_id, risk_score, risk_level, assessment_type, 
    result, reason, assessment_date, assessed_by, status, 
    risk_components, rules_applied, exclusions, coverage_limits, created_at
)
VALUES (
    3, 1768213414884, 62, 'ELEVATED', 'HEALTH',
    'REVIEW_REQUIRED', 'Elevated risk detected. Requires manual underwriter review.', NOW(), 'AUTOMATED_SYSTEM', 'PENDING_REVIEW',
    JSON_OBJECT(
        'ageRisk', 35,
        'bmiRisk', 40,
        'bmiStatus', 'obese',
        'preExistingConditionsRisk', 50,
        'conditionCount', 2,
        'lifestyleRisk', 25,
        'tobaccoUse', true,
        'medicalHistoryRisk', 20,
        'comorbidityMultiplier', 1.3
    ),
    JSON_ARRAY('ELEVATED_RISK'),
    JSON_ARRAY('High BMI', 'Tobacco use'),
    JSON_OBJECT('coverage', 'LIMITED', 'premiumFactor', 1.25),
    NOW()
);
```

### Motor Insurance Assessment - Low Risk
```sql
INSERT INTO risk_assessments (
    application_id, customer_id, risk_score, risk_level, assessment_type, 
    result, reason, assessment_date, assessed_by, status, 
    risk_components, rules_applied, exclusions, coverage_limits, created_at
)
VALUES (
    4, 1768213414885, 18, 'LOW', 'MOTOR',
    'APPROVED', 'Low risk driver. Approved with standard premium.', NOW(), 'AUTOMATED_SYSTEM', 'COMPLETED',
    JSON_OBJECT(
        'driverAgeRisk', 30,
        'drivingExperienceRisk', 25,
        'licenseTypeRisk', 15,
        'vehicleAgeRisk', 12,
        'engineCCRisk', 15,
        'claimFrequencyRisk', 10,
        'locationRisk', 10,
        'drivingHistoryPenalty', 0,
        'motorMultiplier', 1.0
    ),
    JSON_ARRAY('LOW_RISK_DRIVER'),
    JSON_ARRAY(),
    JSON_OBJECT('coverage', 'COMPREHENSIVE', 'premiumFactor', 0.85),
    NOW()
);

-- Motor Insurance Assessment - Moderate Risk
INSERT INTO risk_assessments (
    application_id, customer_id, risk_score, risk_level, assessment_type, 
    result, reason, assessment_date, assessed_by, status, 
    risk_components, rules_applied, exclusions, coverage_limits, created_at
)
VALUES (
    5, 1768213414886, 42, 'MODERATE', 'MOTOR',
    'APPROVED', 'Moderate risk driver. Approved with adjusted premium.', NOW(), 'AUTOMATED_SYSTEM', 'COMPLETED',
    JSON_OBJECT(
        'driverAgeRisk', 40,
        'drivingExperienceRisk', 20,
        'licenseTypeRisk', 20,
        'vehicleAgeRisk', 18,
        'engineCCRisk', 20,
        'claimFrequencyRisk', 15,
        'locationRisk', 15,
        'drivingHistoryPenalty', 5,
        'motorMultiplier', 1.1
    ),
    JSON_ARRAY('MODERATE_RISK_DRIVER'),
    JSON_ARRAY(),
    JSON_OBJECT('coverage', 'THIRD_PARTY', 'premiumFactor', 1.1),
    NOW()
);

-- Motor Insurance Assessment - High Risk
INSERT INTO risk_assessments (
    application_id, customer_id, risk_score, risk_level, assessment_type, 
    result, reason, assessment_date, assessed_by, status, 
    risk_components, rules_applied, exclusions, coverage_limits, created_at
)
VALUES (
    6, 1768213414887, 85, 'HIGH', 'MOTOR',
    'DECLINED', 'High risk driver with poor record. Application declined.', NOW(), 'AUTOMATED_SYSTEM', 'COMPLETED',
    JSON_OBJECT(
        'driverAgeRisk', 50,
        'drivingExperienceRisk', 15,
        'licenseTypeRisk', 25,
        'vehicleAgeRisk', 25,
        'engineCCRisk', 30,
        'claimFrequencyRisk', 30,
        'locationRisk', 20,
        'drivingHistoryPenalty', 25,
        'motorMultiplier', 1.5
    ),
    JSON_ARRAY('HIGH_RISK_DRIVER'),
    JSON_ARRAY('Multiple claims', 'Poor driving record', 'High-risk vehicle'),
    JSON_OBJECT('coverage', 'DECLINED', 'premiumFactor', 0),
    NOW()
);
```

### Life Insurance Assessment
```sql
INSERT INTO risk_assessments (
    application_id, customer_id, risk_score, risk_level, assessment_type, 
    result, reason, assessment_date, assessed_by, status, 
    risk_components, rules_applied, exclusions, coverage_limits, created_at
)
VALUES (
    7, 1768213414888, 28, 'MODERATE', 'LIFE',
    'APPROVED', 'Moderate health risk. Approved with standard coverage.', NOW(), 'AUTOMATED_SYSTEM', 'COMPLETED',
    JSON_OBJECT(
        'ageRisk', 25,
        'occupationRisk', 20,
        'healthStatusRisk', 35,
        'lifestyleRisk', 20
    ),
    JSON_ARRAY('MODERATE_LIFE_RISK'),
    JSON_ARRAY(),
    JSON_OBJECT('coverage', 'STANDARD', 'premiumFactor', 0.95),
    NOW()
);
```

---

## 3. Update Existing Records

### Update Assessment Status
```sql
-- Update assessment to ESCALATED status
UPDATE risk_assessments 
SET status = 'ESCALATED', 
    reason = 'Escalated for manual underwriter review',
    assessment_date = NOW()
WHERE id = 3;
```

### Update Risk Rule Premium
```sql
-- Update Health Insurance Low Risk premium
UPDATE risk_rules 
SET premium = '0.75', 
    label = 'Health Insurance - Low Risk (Updated)'
WHERE product_type = 'HEALTH' AND score_min = 0 AND score_max = 25;
```

---

## 4. Query Examples for Data Verification

### View All Risk Rules
```sql
SELECT id, product_type, label, score_min, score_max, decision, premium, created_at
FROM risk_rules
ORDER BY product_type, score_min;
```

### View All Risk Assessments
```sql
SELECT id, application_id, customer_id, risk_score, risk_level, assessment_type, result, status, created_at
FROM risk_assessments
ORDER BY created_at DESC;
```

### View Assessments by Status
```sql
SELECT id, application_id, customer_id, risk_score, result, status, created_at
FROM risk_assessments
WHERE status = 'COMPLETED'
ORDER BY created_at DESC;
```

### View Assessments by Insurance Type
```sql
SELECT id, application_id, customer_id, risk_score, risk_level, result, status, created_at
FROM risk_assessments
WHERE assessment_type = 'HEALTH'
ORDER BY created_at DESC;
```

### View High Risk Assessments
```sql
SELECT id, application_id, customer_id, risk_score, risk_level, result, reason, status, created_at
FROM risk_assessments
WHERE risk_level IN ('ELEVATED', 'HIGH')
ORDER BY risk_score DESC;
```

### View Assessments by Customer
```sql
SELECT id, application_id, risk_score, risk_level, assessment_type, result, status, created_at
FROM risk_assessments
WHERE customer_id = 1768213414882
ORDER BY created_at DESC;
```

### Count Assessments by Result
```sql
SELECT result, COUNT(*) as count
FROM risk_assessments
GROUP BY result;
```

### Count Assessments by Status
```sql
SELECT status, COUNT(*) as count
FROM risk_assessments
GROUP BY status;
```

### View Rules Applied in Assessments
```sql
SELECT id, application_id, risk_score, assessment_type, rules_applied, created_at
FROM risk_assessments
ORDER BY created_at DESC;
```

---

## 5. Data Cleanup (Use with Caution)

### Delete All Test Assessments
```sql
DELETE FROM risk_assessments
WHERE assessment_date < DATE_SUB(NOW(), INTERVAL 30 DAY);
```

### Reset Assessments Table
```sql
TRUNCATE TABLE risk_assessments;
```

### Reset Rules Table (Careful - System Defined)
```sql
TRUNCATE TABLE risk_rules;
```

---

## Notes

- Always execute `SET FOREIGN_KEY_CHECKS=0;` before truncating if you have foreign key constraints
- Use `SET FOREIGN_KEY_CHECKS=1;` to re-enable constraints
- Times are stored in UTC format (NOW() function)
- JSON fields store complex nested data structures
- Risk scores range from 0-100
- Application IDs and Customer IDs must be unique per assessment
- Use `LIMIT` clause when querying large datasets to avoid performance issues

## Example: Complete Setup Script
```sql
CREATE DATABASE IF NOT EXISTS riskguard_risk;
USE riskguard_risk;

-- Insert all health insurance rules
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, created_at)
VALUES 
('HEALTH', 'Health Insurance - Low Risk', 0, 25, 'APPROVED', '0.8', 75, 100, 25, NOW()),
('HEALTH', 'Health Insurance - Moderate Risk', 26, 50, 'APPROVED', '1.0', 75, 100, 50, NOW()),
('HEALTH', 'Health Insurance - Elevated Risk', 51, 75, 'REVIEW_REQUIRED', '1.25', 65, 100, 50, NOW()),
('HEALTH', 'Health Insurance - High Risk', 76, 100, 'DECLINED', '1.5', 60, 100, 50, NOW());

-- Verify rules were inserted
SELECT COUNT(*) as total_rules FROM risk_rules;
```

