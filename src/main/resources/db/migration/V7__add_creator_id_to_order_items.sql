-- Phase 1: Add creator_id to order_items table
-- This allows tracking which creator a product belongs to at the time of purchase
-- Enables proper sales tracking without cross-module repository access

ALTER TABLE order_items
ADD COLUMN creator_id BIGINT;

-- Add index for better query performance when filtering by creator
CREATE INDEX idx_order_items_creator_id ON order_items(creator_id);

-- Add comment to document the purpose
COMMENT ON COLUMN order_items.creator_id IS 'Reference to the creator who owns the product (snapshot at purchase time)';
