-- Adds the missing column used for db.json mapping.
-- Safe to run multiple times in many environments; if your MySQL version doesn't support IF NOT EXISTS for ADD COLUMN,
-- comment this out and add the column manually.

ALTER TABLE risk_reports
    ADD COLUMN IF NOT EXISTS approval_rate INT NULL;

