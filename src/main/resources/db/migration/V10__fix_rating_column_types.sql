-- ============================================
-- Fix rating column types from NUMERIC to DOUBLE PRECISION
-- to match entity definitions (Double type)
-- ============================================

-- Fix creators.rating column type
ALTER TABLE creators
    ALTER COLUMN rating TYPE DOUBLE PRECISION;

-- Update constraint for creators.rating
ALTER TABLE creators
    DROP CONSTRAINT IF EXISTS chk_creators_rating;

ALTER TABLE creators
    ADD CONSTRAINT chk_creators_rating CHECK (rating >= 0 AND rating <= 5);

-- Fix products.rating column type
ALTER TABLE products
    ALTER COLUMN rating TYPE DOUBLE PRECISION;

-- Update constraint for products.rating
ALTER TABLE products
    DROP CONSTRAINT IF EXISTS chk_products_rating;

ALTER TABLE products
    ADD CONSTRAINT chk_products_rating CHECK (rating >= 0 AND rating <= 5);
