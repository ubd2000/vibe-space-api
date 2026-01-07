-- ============================================
-- Add Korean comments to cart_items table
-- ============================================

-- Cart items table comment
COMMENT ON TABLE cart_items IS '장바구니 아이템 테이블 - 사용자의 장바구니에 담긴 상품 정보';

-- Cart items column comments
COMMENT ON COLUMN cart_items.id IS '장바구니 아이템 ID';
COMMENT ON COLUMN cart_items.user_id IS '사용자 ID (users 테이블 참조)';
COMMENT ON COLUMN cart_items.product_id IS '상품 ID (products 테이블 참조)';
COMMENT ON COLUMN cart_items.quantity IS '상품 수량';
COMMENT ON COLUMN cart_items.added_at IS '장바구니 추가 시간';
COMMENT ON COLUMN cart_items.updated_at IS '마지막 수정 시간';