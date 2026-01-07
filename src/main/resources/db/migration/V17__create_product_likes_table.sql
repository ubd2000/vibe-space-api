-- V17: Create product_likes table
CREATE TABLE product_likes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_pl_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_pl_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT uq_pl_user_product UNIQUE (user_id, product_id)
);

CREATE INDEX idx_pl_user ON product_likes(user_id);
CREATE INDEX idx_pl_product ON product_likes(product_id);
