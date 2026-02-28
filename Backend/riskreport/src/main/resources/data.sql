-- Seed minimal db.json table if empty (runs only when spring.sql.init.mode is not 'never')
INSERT INTO risk_reports_min (id, report_id, generated_date, average_risk_score, approval_rate)
SELECT * FROM (
    SELECT 1 AS id, 'RPT-1770370963723' AS report_id, '2026-02-06 09:42:43.723' AS generated_date, 44 AS average_risk_score, 60 AS approval_rate
    UNION ALL SELECT 2, 'RPT-1770371165591', '2026-02-06 09:46:05.591', 44, 60
    UNION ALL SELECT 3, 'RPT-1770371281727', '2026-02-06 09:48:01.727', 44, 60
    UNION ALL SELECT 4, 'RPT-1770371591908', '2026-02-06 09:53:11.908', 44, 60
    UNION ALL SELECT 5, 'RPT-1770371985407', '2026-02-06 09:59:45.407', 44, 60
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM risk_reports_min);

