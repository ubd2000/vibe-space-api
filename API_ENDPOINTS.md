# Vibe Space API Endpoints

## 📋 API Documentation

Base URL: `http://localhost:8081/api`

**Swagger UI**: http://localhost:8081/swagger-ui.html

---

## 🔐 Authentication API (`/api/auth`) - 공개

### POST `/api/auth/register`
**회원가입 및 자동 로그인**
```json
Request:
{
  "email": "user@example.com",
  "username": "testuser",
  "password": "password123",
  "nickname": "홍길동"
}

Response:
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "username": "testuser",
  "email": "user@example.com",
  "role": "CUSTOMER"
}
```

### POST `/api/auth/login`
**로그인**
```json
Request:
{
  "usernameOrEmail": "testuser",  // 사용자명 또는 이메일
  "password": "password123"
}

Response:
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "username": "testuser",
  "email": "user@example.com",
  "role": "CUSTOMER"
}
```

### GET `/api/auth/me`
**현재 인증된 사용자 정보**
```
Headers:
  Authorization: Bearer {token}

Response:
{
  "accessToken": "",
  "username": "testuser",
  "email": "user@example.com",
  "role": "CUSTOMER"
}
```

---

## 👤 Users API (`/api/users`) - 🔒 인증 필요

### POST `/api/users`
**사용자 생성 (관리자)**
```json
{
  "email": "user@example.com",
  "username": "username",
  "passwordHash": "hashed_password",
  "nickname": "홍길동",
  "role": "CUSTOMER"
}
```

**참고**: 일반 회원가입은 `/api/auth/register` 사용

### GET `/api/users/{userId}`
**사용자 조회**

### GET `/api/users/email/{email}`
**이메일로 사용자 조회**

### GET `/api/users/username/{username}`
**사용자명으로 조회**

### GET `/api/users/active`
**활성 사용자 목록**

### PATCH `/api/users/{userId}`
**사용자 정보 수정**
```json
{
  "nickname": "홍길동",
  "introduction": "자기소개",
  "profileImageUrl": "https://..."
}
```

### PATCH `/api/users/{userId}/role`
**역할 변경 (관리자)**
```json
{
  "newRole": "CREATOR"
}
```

### PATCH `/api/users/{userId}/deactivate`
**사용자 비활성화**

### DELETE `/api/users/{userId}`
**사용자 삭제 (소프트 삭제)**

---

## 🎨 Creators API (`/api/creators`)

### POST `/api/creators`
**크리에이터 등록**
```json
{
  "userId": 1,
  "displayName": "아티스트명",
  "description": "크리에이터 소개",
  "avatarUrl": "https://..."
}
```

### GET `/api/creators`
**모든 크리에이터 조회**

### GET `/api/creators/verified`
**인증된 크리에이터만 조회**

### GET `/api/creators/{creatorId}`
**크리에이터 상세 조회**

### GET `/api/creators/user/{userId}`
**User ID로 크리에이터 조회**

### GET `/api/creators/top-followers`
**팔로워 많은 순**

### GET `/api/creators/top-rated`
**평점 높은 순**

### PATCH `/api/creators/{creatorId}`
**크리에이터 정보 수정**

### POST `/api/creators/{creatorId}/verify`
**크리에이터 인증 (관리자)**

### DELETE `/api/creators/{creatorId}`
**크리에이터 비활성화**

---

## 🛍️ Products API (`/api/products`)

### POST `/api/products`
**제품 등록 (관리자)**
```json
{
  "name": "제품명",
  "description": "제품 설명",
  "price": 29.99,
  "stock": 100
}
```

### GET `/api/products`
**모든 제품 조회**

### GET `/api/products/active`
**활성 제품만 조회**

### GET `/api/products/search`
**제품 검색**
- Query Params:
  - `q`: 검색어 (이름, 설명)
  - `category`: 카테고리 슬러그
  - `minPrice`: 최소 가격
  - `maxPrice`: 최대 가격



### GET `/api/products/{productId}`
**제품 상세 조회**

### PATCH `/api/products/{productId}/stock`
**재고 업데이트 (관리자)**
```json
{
  "newStock": 50
}
```

### DELETE `/api/products/{productId}`
**제품 비활성화 (관리자)**

---

## 🛒 Cart API (`/api/cart`)

### POST `/api/cart/items`
**장바구니에 추가**
```json
{
  "userId": 1,
  "productId": 10,
  "quantity": 2
}
```

### GET `/api/cart/user/{userId}`
**사용자 장바구니 조회**

### GET `/api/cart/user/{userId}/product/{productId}`
**특정 아이템 조회**

### PATCH `/api/cart/user/{userId}/product/{productId}`
**수량 변경**
```json
{
  "quantity": 5
}
```

### DELETE `/api/cart/user/{userId}/product/{productId}`
**아이템 삭제**

### DELETE `/api/cart/user/{userId}`
**장바구니 비우기**

### GET `/api/cart/user/{userId}/product/{productId}/exists`
**아이템 존재 확인**

---

## 📦 Orders API (`/api/orders`)

### POST `/api/orders`
**주문 생성**
```json
{
  "userId": 1,
  "items": [
    {
      "productId": 10,
      "productName": "제품명",
      "unitPrice": 29.99,
      "quantity": 2,
      "creatorId": 5
    }
  ],
  "subtotal": 59.98,
  "tax": 5.99
}
```

### GET `/api/orders/{orderId}`
**주문 조회**

### GET `/api/orders/number/{orderNumber}`
**주문 번호로 조회**

### GET `/api/orders/user/{userId}`
**사용자 주문 목록**

### GET `/api/orders/status/{status}`
**상태별 주문 조회**
- Status: `PENDING`, `PAYMENT_PROCESSING`, `PAID`, `COMPLETED`, `CANCELLED`, `REFUNDED`

### PATCH `/api/orders/{orderId}/status`
**주문 상태 변경**
```json
{
  "status": "PAID"
}
```

### PATCH `/api/orders/{orderId}/payment`
**결제 정보 업데이트**
```json
{
  "paymentMethod": "CREDIT_CARD",
  "paymentTransactionId": "TXN123456"
}
```

---

## ⭐ Reviews API (`/api/reviews`)

### POST `/api/reviews`
**리뷰 작성**
```json
{
  "productId": 10,
  "userId": 1,
  "rating": 5,
  "content": "정말 좋은 제품입니다!"
}
```

### GET `/api/reviews/{reviewId}`
**리뷰 조회**

### GET `/api/reviews/product/{productId}`
**제품 리뷰 목록**

### GET `/api/reviews/user/{userId}`
**사용자 리뷰 목록**

### GET `/api/reviews/product/{productId}/average`
**제품 평균 평점**

### PATCH `/api/reviews/{reviewId}`
**리뷰 수정**
```json
{
  "rating": 4,
  "content": "수정된 리뷰 내용"
}
```

### DELETE `/api/reviews/{reviewId}`
**리뷰 삭제**

### POST `/api/reviews/{reviewId}/helpful`
**도움됨 표시**

### POST `/api/reviews/{reviewId}/helpful`
**도움됨 표시**


---

## 📝 Posts API (`/api/posts`)

### POST `/api/posts`
**게시글 작성**
```json
{
  "authorId": 1,
  "title": "게시글 제목",
  "content": "게시글 내용",
  "category": "GENERAL",
  "imageUrl": "https://..."
}
```

### GET `/api/posts`
**활성 게시글 목록**

### GET `/api/posts/{postId}`
**게시글 조회**

### GET `/api/posts/category/{category}`
**카테고리별 게시글**

### GET `/api/posts/author/{authorId}`
**작성자별 게시글**

### GET `/api/posts/popular?limit=10`
**인기 게시글 (조회수 높은 순)**

### PATCH `/api/posts/{postId}`
**게시글 수정**
```json
{
  "title": "수정된 제목",
  "content": "수정된 내용",
  "imageUrl": "https://..."
}
```

### DELETE `/api/posts/{postId}`
**게시글 삭제 (소프트 삭제)**

### POST `/api/posts/{postId}/view`
**조회수 증가**

### POST `/api/posts/{postId}/like`
**좋아요**

### PATCH `/api/posts/{postId}/pin`
**게시글 고정/해제 (관리자)**

---

## 📊 Response Format

### Success Response
```json
{
  "id": 1,
  "name": "Example",
  "createdAt": "2025-01-01T12:00:00"
}
```

### Error Response
```json
{
  "timestamp": "2025-01-01T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Resource not found",
  "path": "/api/users/999"
}
```

### HTTP Status Codes
- `200 OK` - 성공
- `201 Created` - 생성 성공
- `204 No Content` - 삭제 성공
- `400 Bad Request` - 잘못된 요청
- `404 Not Found` - 리소스 없음
- `500 Internal Server Error` - 서버 오류

---

## 🔐 Authentication

JWT Bearer Token 기반 인증이 적용되어 있습니다.

### 인증 방법

1. `/api/auth/register` 또는 `/api/auth/login`으로 토큰 발급
2. 인증 필요한 엔드포인트 호출 시 헤더에 토큰 포함:

```
Authorization: Bearer {JWT_TOKEN}
```

### 토큰 정보
- **만료 시간**: 10분
- **갱신**: 만료 시 재로그인 필요
- **보안**: HS512 알고리즘 사용

### 인증 필요 엔드포인트
- `/api/users/**` (사용자 관리)
- `/api/orders/**` (주문 관리)
- `/api/cart/**` (장바구니)
- `/api/wishlists/**` (위시리스트)
- `/api/follows/**` (팔로우)
- 기타 민감한 작업

### 공개 엔드포인트
- `/api/auth/**` (인증)
- `/api/products/**` (GET만)
- `/api/creators/**` (GET만)
- `/api/reviews/**` (GET만)
- `/api/posts/**` (GET만)

---

## 📌 주요 참고사항

1. **포트**: 애플리케이션은 `8081` 포트에서 실행됩니다
2. **데이터베이스**: PostgreSQL (`vibespace` 데이터베이스)
3. **타임스탬프**: 모든 날짜는 ISO 8601 형식
4. **페이지네이션**: 현재 미구현 (향후 추가 예정)
5. **필터링/정렬**: 일부 엔드포인트만 지원

---

## 🚀 Quick Start

### 1. 애플리케이션 실행
```bash
./gradlew bootRun
```

### 2. API 테스트 (예시)
```bash
# 제품 목록 조회
curl http://localhost:8081/api/products

# 사용자 생성
curl -X POST http://localhost:8081/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "username": "testuser",
    "passwordHash": "hashed123",
    "nickname": "테스트 사용자"
  }'

# 장바구니에 추가
curl -X POST http://localhost:8081/api/cart/items \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "productId": 10,
    "quantity": 2
  }'
```

---

## 📚 모듈별 Controller

| 모듈 | Controller | 엔드포인트 수 |
|------|-----------|------------|
| User | UserController | 8 |
| Creator | CreatorController | 10 |
| Catalog | ProductController | 6 |
| Order | OrderController | 7 |
| Order | CartController | 7 |
| Community | ReviewController | 8 |
| Community | PostController | 11 |
| **Total** | **7 Controllers** | **57 endpoints** |

---

## 📝 변경 이력

### v1.1 (2026년 1월)
- **User API 필드명 변경** (프로필 화면 용어 통일)
  - `fullName` → `nickname` (화면 표시용 닉네임)
  - `avatarUrl` → `profileImageUrl` (프로필 이미지 URL)
  - `bio` → `introduction` (자기소개)
- **Spring Security 적용** (JWT 기반 인증)
  - 모든 인증 필요 엔드포인트에 Bearer 토큰 필수
  - JWT 토큰 만료 시간: 10분

### v1.0 (2025년 1월)
- 초기 API 구현
- 7개 컨트롤러, 57개 엔드포인트

---

**최종 업데이트**: 2026년 1월 6일
**현재 버전**: 1.1
**인증**: JWT Bearer Token (10분 만료)
