-- Health Insurance Rules
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('health', 'Health Insurance - Low Risk', 0, 35, 'APPROVED', '0.9', 65, 30, 30, '["Age between 18-65", "No critical pre-existing conditions", "Clean medical history"]', NOW());

INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('health', 'Health Insurance - Medium Risk', 31, 60, 'REVIEW_REQUIRED', '1.0', 75, 60, 40, '["Some pre-existing conditions", "Age between 50-70", "Moderate medical history"]', NOW());

INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('health', 'Health Insurance - High Risk', 61, 100, 'DECLINED', '1.5', 80, 100, 50, '["Critical pre-existing conditions", "Age over 70", "Poor medical history"]', NOW());

-- Motor Insurance Rules
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('motor', 'Motor Insurance - Low Risk', 0, 35, 'APPROVED', '0.8', 70, 30, 25, '["Experienced driver", "Good driving record", "New/well-maintained vehicle"]', NOW());

INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('motor', 'Motor Insurance - Medium Risk', 35, 65, 'REVIEW_REQUIRED', '1.0', 75, 65, 40, '["Some claims history", "Moderate vehicle age", "Young driver"]', NOW());

INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('motor', 'Motor Insurance - High Risk', 65, 100, 'DECLINED', '1.8', 85, 100, 50, '["Multiple accidents", "Old vehicle", "Poor driving history"]', NOW());

-- Life Insurance Rules
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('life', 'Life Insurance - Low Risk', 0, 35, 'APPROVED', '0.85', 65, 30, 25, '["Age below 50", "Good health status", "Safe occupation"]', NOW());

INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('life', 'Life Insurance - Medium Risk', 35, 65, 'REVIEW_REQUIRED', '1.1', 70, 65, 40, '["Age 50-60", "Fair health status", "Moderate risk occupation"]', NOW());

INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('life', 'Life Insurance - High Risk', 65, 100, 'DECLINED', '2.0', 75, 100, 50, '["Age over 65", "Poor health status", "High risk occupation"]', NOW());

-- General Insurance Rules
INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('general', 'General Insurance - Low Risk', 0, 40, 'APPROVED', '0.95', 100, 40, 35, '["Standard risk profile", "No history of claims"]', NOW());

INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('general', 'General Insurance - Medium Risk', 40, 70, 'REVIEW_REQUIRED', '1.2', 100, 70, 45, '["Moderate risk factors", "Some claim history"]', NOW());

INSERT INTO risk_rules (product_type, label, score_min, score_max, decision, premium, age_limit, max_risk_score, auto_approve_threshold, rules, created_at) VALUES
('general', 'General Insurance - High Risk', 70, 100, 'DECLINED', '2.5', 100, 100, 60, '["High risk factors", "Significant claim history"]', NOW());

