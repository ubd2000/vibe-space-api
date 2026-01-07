-- Create wishlist_items table
CREATE TABLE wishlist_items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_wishlist_user_product UNIQUE (user_id, product_id)
);

CREATE INDEX idx_wishlist_items_user_id ON wishlist_items(user_id);
CREATE INDEX idx_wishlist_items_product_id ON wishlist_items(product_id);

COMMENT ON TABLE wishlist_items IS 'User wishlist items';
COMMENT ON COLUMN wishlist_items.user_id IS 'Reference to users.id';
COMMENT ON COLUMN wishlist_items.product_id IS 'Reference to products.id';
