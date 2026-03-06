-- ============================================================
-- INSERT PREMIUM LIFE INSURANCE PRODUCT
-- Run this in MySQL Workbench
-- ============================================================

USE riskguard;

INSERT INTO products (
    name,
    description,
    product_type,
    coverage_level,
    base_price,
    min_coverage,
    max_coverage,
    created_at,
    updated_at
) VALUES (
    'Premium Life Insurance',
    'Premium Life Insurance provides comprehensive life coverage with higher sum assured, additional riders, and premium benefits for you and your family.',
    'LIFE',
    'PREMIUM',
    5000.00,
    500000.00,
    5000000.00,
    NOW(),
    NOW()
);

-- Verify the insert
SELECT * FROM products WHERE name = 'Premium Life Insurance';

-- Show all products
SELECT id, name, product_type, coverage_level, base_price, min_coverage, max_coverage FROM products;

