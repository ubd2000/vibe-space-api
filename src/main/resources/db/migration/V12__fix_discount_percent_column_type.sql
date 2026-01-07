-- ============================================
-- Fix discount_percent column type from NUMERIC to DOUBLE PRECISION
-- to match entity definition (Double type)
-- ============================================

ALTER TABLE products
    ALTER COLUMN discount_percent TYPE DOUBLE PRECISION;
