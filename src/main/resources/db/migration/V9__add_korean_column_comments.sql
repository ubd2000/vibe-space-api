-- ============================================
-- Add Korean column comments to all tables
-- ============================================

-- Users table comments
COMMENT ON COLUMN users.id IS '사용자 ID';
COMMENT ON COLUMN users.email IS '이메일 주소';
COMMENT ON COLUMN users.username IS '사용자명';
COMMENT ON COLUMN users.password_hash IS '비밀번호 해시';
COMMENT ON COLUMN users.full_name IS '전체 이름';
COMMENT ON COLUMN users.avatar_url IS '프로필 이미지 URL';
COMMENT ON COLUMN users.bio IS '자기소개';
COMMENT ON COLUMN users.role IS '역할 (CUSTOMER, CREATOR, ADMIN, MODERATOR)';
COMMENT ON COLUMN users.active IS '활성화 상태';
COMMENT ON COLUMN users.email_verified IS '이메일 인증 여부';
COMMENT ON COLUMN users.last_login_at IS '마지막 로그인 시간';
COMMENT ON COLUMN users.created_at IS '생성 시간';
COMMENT ON COLUMN users.updated_at IS '수정 시간';
COMMENT ON COLUMN users.deleted_at IS '삭제 시간 (소프트 삭제)';

-- Categories table comments
COMMENT ON COLUMN categories.id IS '카테고리 ID';
COMMENT ON COLUMN categories.name IS '카테고리명';
COMMENT ON COLUMN categories.slug IS 'URL 친화적 카테고리명';
COMMENT ON COLUMN categories.description IS '설명';
COMMENT ON COLUMN categories.icon_url IS '아이콘 URL';
COMMENT ON COLUMN categories.parent_id IS '부모 카테고리 ID';
COMMENT ON COLUMN categories.level IS '카테고리 레벨 (1=최상위, 2=하위, 3=말단)';
COMMENT ON COLUMN categories.display_order IS '표시 순서';
COMMENT ON COLUMN categories.active IS '활성화 상태';
COMMENT ON COLUMN categories.created_at IS '생성 시간';
COMMENT ON COLUMN categories.updated_at IS '수정 시간';

-- Products table comments
COMMENT ON COLUMN products.id IS '상품 ID';
COMMENT ON COLUMN products.name IS '상품명';
COMMENT ON COLUMN products.description IS '상품 설명';
COMMENT ON COLUMN products.price IS '판매 가격';
COMMENT ON COLUMN products.original_price IS '원가';
COMMENT ON COLUMN products.discount_percent IS '할인율 (%)';
COMMENT ON COLUMN products.stock IS '재고 수량';
COMMENT ON COLUMN products.creator_id IS '크리에이터 ID (느슨한 결합)';
COMMENT ON COLUMN products.category_id IS '카테고리 ID';
COMMENT ON COLUMN products.likes IS '좋아요 수';
COMMENT ON COLUMN products.views IS '조회수';
COMMENT ON COLUMN products.sales IS '판매 수량';
COMMENT ON COLUMN products.rating IS '평균 평점';
COMMENT ON COLUMN products.review_count IS '리뷰 개수';
COMMENT ON COLUMN products.active IS '활성화 상태';
COMMENT ON COLUMN products.featured IS '추천 상품 여부';
COMMENT ON COLUMN products.created_at IS '생성 시간';
COMMENT ON COLUMN products.updated_at IS '수정 시간';
COMMENT ON COLUMN products.deleted_at IS '삭제 시간 (소프트 삭제)';

-- Orders table comments
COMMENT ON COLUMN orders.id IS '주문 ID';
COMMENT ON COLUMN orders.user_id IS '사용자 ID';
COMMENT ON COLUMN orders.order_number IS '주문 번호';
COMMENT ON COLUMN orders.subtotal IS '소계 금액';
COMMENT ON COLUMN orders.tax IS '세금';
COMMENT ON COLUMN orders.total IS '총 금액';
COMMENT ON COLUMN orders.status IS '주문 상태 (PENDING, PAID, COMPLETED, CANCELLED, REFUNDED)';
COMMENT ON COLUMN orders.payment_method IS '결제 수단';
COMMENT ON COLUMN orders.payment_transaction_id IS '결제 트랜잭션 ID';
COMMENT ON COLUMN orders.paid_at IS '결제 완료 시간';
COMMENT ON COLUMN orders.completed_at IS '주문 완료 시간';
COMMENT ON COLUMN orders.created_at IS '생성 시간';
COMMENT ON COLUMN orders.updated_at IS '수정 시간';

-- Order items table comments
COMMENT ON COLUMN order_items.id IS '주문 항목 ID';
COMMENT ON COLUMN order_items.order_id IS '주문 ID';
COMMENT ON COLUMN order_items.product_id IS '상품 ID';
COMMENT ON COLUMN order_items.product_name IS '상품명 (구매 시점 스냅샷)';
COMMENT ON COLUMN order_items.creator_id IS '크리에이터 ID';
COMMENT ON COLUMN order_items.unit_price IS '단가';
COMMENT ON COLUMN order_items.quantity IS '수량';
COMMENT ON COLUMN order_items.subtotal IS '소계 금액';
COMMENT ON COLUMN order_items.created_at IS '생성 시간';

-- Posts table comments
COMMENT ON COLUMN posts.id IS '게시글 ID';
COMMENT ON COLUMN posts.title IS '제목';
COMMENT ON COLUMN posts.author_id IS '작성자 ID';
COMMENT ON COLUMN posts.content IS '본문 내용';
COMMENT ON COLUMN posts.content_preview IS '내용 미리보기';
COMMENT ON COLUMN posts.image_url IS '대표 이미지 URL';
COMMENT ON COLUMN posts.category IS '카테고리';
COMMENT ON COLUMN posts.views IS '조회수';
COMMENT ON COLUMN posts.likes IS '좋아요 수';
COMMENT ON COLUMN posts.comment_count IS '댓글 수';
COMMENT ON COLUMN posts.pinned IS '고정 게시글 여부';
COMMENT ON COLUMN posts.active IS '활성화 상태';
COMMENT ON COLUMN posts.created_at IS '생성 시간';
COMMENT ON COLUMN posts.updated_at IS '수정 시간';
COMMENT ON COLUMN posts.deleted_at IS '삭제 시간 (소프트 삭제)';

-- Comments table comments
COMMENT ON COLUMN comments.id IS '댓글 ID';
COMMENT ON COLUMN comments.post_id IS '게시글 ID';
COMMENT ON COLUMN comments.author_id IS '작성자 ID';
COMMENT ON COLUMN comments.parent_id IS '부모 댓글 ID (대댓글인 경우)';
COMMENT ON COLUMN comments.content IS '댓글 내용';
COMMENT ON COLUMN comments.likes IS '좋아요 수';
COMMENT ON COLUMN comments.active IS '활성화 상태';
COMMENT ON COLUMN comments.created_at IS '생성 시간';
COMMENT ON COLUMN comments.updated_at IS '수정 시간';
COMMENT ON COLUMN comments.deleted_at IS '삭제 시간 (소프트 삭제)';

-- Reviews table comments
COMMENT ON COLUMN reviews.id IS '리뷰 ID';
COMMENT ON COLUMN reviews.product_id IS '상품 ID';
COMMENT ON COLUMN reviews.user_id IS '사용자 ID';
COMMENT ON COLUMN reviews.rating IS '평점 (1-5점)';
COMMENT ON COLUMN reviews.content IS '리뷰 내용';
COMMENT ON COLUMN reviews.helpful_count IS '도움됨 수';
COMMENT ON COLUMN reviews.verified IS '구매 확인된 리뷰 여부';
COMMENT ON COLUMN reviews.created_at IS '생성 시간';
COMMENT ON COLUMN reviews.updated_at IS '수정 시간';
COMMENT ON COLUMN reviews.deleted_at IS '삭제 시간 (소프트 삭제)';
