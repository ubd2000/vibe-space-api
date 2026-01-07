# Vibe Space API

크리에이터 마켓플레이스 및 커뮤니티 플랫폼 백엔드 API

## 📋 프로젝트 개요

**Vibe Space**는 크리에이터들이 자신의 콘텐츠와 상품을 판매하고, 팬들과 소통할 수 있는 통합 플랫폼입니다.

### 주요 기능
- 👤 **사용자 관리**: JWT 기반 인증, 회원가입, 로그인
- 🎨 **크리에이터**: 크리에이터 프로필, 인증, 통계
- 🛍️ **상품 관리**: 디지털/물리적 상품 등록 및 판매
- 🛒 **주문 처리**: 장바구니, 주문, 결제 프로세스
- ⭐ **커뮤니티**: 리뷰, 게시글, 댓글 시스템

## 🏗️ 아키텍처

### Spring Modulith 기반 모듈형 모놀리스

```
com.vibe.space/
├── user/          # 사용자 & 인증
├── creator/       # 크리에이터 관리
├── catalog/       # 상품 카탈로그
├── order/         # 주문 & 장바구니
├── community/     # 리뷰 & 게시글
└── config/        # 공통 설정
```

### 핵심 원칙
- ✅ **모듈 경계 강화**: DTO 기반 통신, internal 패키지 캡슐화
- ✅ **이벤트 기반 통신**: ApplicationModuleListener 활용
- ✅ **Transactional Outbox**: 신뢰성 있는 이벤트 발행
- ✅ **테스트 커버리지**: 71개 테스트 100% 통과

## 🚀 빠른 시작

### 방법 1: Docker Compose (권장)

#### 사전 요구사항
- Docker 20.10+
- Docker Compose 2.0+

#### 실행

```bash
# 1. 컨테이너 빌드 및 실행
docker-compose up -d

# 2. 로그 확인
docker-compose logs -f app

# 3. 상태 확인
docker-compose ps

# 4. 중지
docker-compose down

# 5. 데이터 포함 완전 삭제
docker-compose down -v
```

애플리케이션이 http://localhost:8081 에서 실행됩니다.

**포함 서비스**:
- PostgreSQL 18 (포트 5432)
- Vibe Space API (포트 8081)

### 방법 2: 로컬 개발 환경

#### 사전 요구사항
- Java 21+
- Kotlin 1.9+
- PostgreSQL 18+
- Gradle 8+

#### 1. 데이터베이스 설정

```bash
# PostgreSQL 데이터베이스 생성
createdb vibespace

# 사용자 생성 (선택사항)
psql -c "CREATE USER admin WITH PASSWORD 'dosel2';"
psql -c "GRANT ALL PRIVILEGES ON DATABASE vibespace TO admin;"
```

#### 2. 애플리케이션 실행

```bash
# 빌드
./gradlew build

# 실행
./gradlew bootRun
```

## 🐳 Docker

### Dockerfile 구조

**Multi-stage build**로 최적화:
- Stage 1: Gradle로 애플리케이션 빌드
- Stage 2: JRE만 포함한 경량 런타임 이미지

### Docker Compose 서비스

```yaml
services:
  postgres:   # PostgreSQL 18 데이터베이스
  app:        # Spring Boot 애플리케이션
```

### 주요 명령어

```bash
# 빌드 및 실행
docker-compose up -d

# 재빌드 (코드 변경 시)
docker-compose up -d --build

# 로그 확인
docker-compose logs -f app        # 앱 로그
docker-compose logs -f postgres   # DB 로그

# 컨테이너 접속
docker-compose exec app sh        # 앱 컨테이너
docker-compose exec postgres psql -U admin -d vibespace  # DB 접속

# 중지 및 삭제
docker-compose down              # 컨테이너만 삭제
docker-compose down -v           # 볼륨 포함 삭제
```

### 환경 변수 커스터마이징

`.env` 파일 생성 (`.env.example` 참고):

```bash
# .env.example을 복사
cp .env.example .env

# 필요한 값 수정
vi .env
```

### Docker만 사용 (Compose 없이)

```bash
# PostgreSQL 실행
docker run -d \
  --name vibe-space-postgres \
  -e POSTGRES_DB=vibespace \
  -e POSTGRES_USER=admin \
  -e POSTGRES_PASSWORD=dosel2 \
  -p 5432:5432 \
  postgres:18-alpine

# 애플리케이션 빌드
docker build -t vibe-space-api .

# 애플리케이션 실행
docker run -d \
  --name vibe-space-api \
  -p 8081:8081 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/vibespace \
  vibe-space-api
```

## 🧪 API 테스트

**Swagger UI**: http://localhost:8081/swagger-ui.html

## 🔐 인증

### JWT Bearer 토큰 방식

#### 회원가입
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "username": "testuser",
    "password": "password123",
    "nickname": "홍길동"
  }'
```

응답:
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "username": "testuser",
  "email": "user@example.com",
  "role": "CUSTOMER"
}
```

#### 로그인
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "usernameOrEmail": "testuser",
    "password": "password123"
  }'
```

#### 인증된 요청
```bash
curl -X GET http://localhost:8081/api/users \
  -H "Authorization: Bearer {YOUR_TOKEN}"
```

### Swagger에서 인증 테스트

1. 우측 상단 🔓 **Authorize** 버튼 클릭
2. Bearer Authentication 필드에 JWT 토큰 입력
3. **Authorize** 클릭
4. 이제 모든 보호된 API 테스트 가능

## 📚 API 문서

### 주요 엔드포인트

| 카테고리 | 엔드포인트 | 인증 | 설명 |
|---------|-----------|------|------|
| 인증 | `POST /api/auth/register` | - | 회원가입 |
| 인증 | `POST /api/auth/login` | - | 로그인 |
| 인증 | `GET /api/auth/me` | ✓ | 현재 사용자 |
| 사용자 | `GET /api/users` | ✓ | 사용자 목록 |
| 상품 | `GET /api/products` | - | 상품 목록 |
| 상품 | `POST /api/products` | ✓ | 상품 등록 |
| 주문 | `GET /api/orders` | ✓ | 주문 목록 |
| 주문 | `POST /api/orders` | ✓ | 주문 생성 |
| 장바구니 | `GET /api/cart` | ✓ | 장바구니 조회 |
| 리뷰 | `GET /api/reviews` | - | 리뷰 목록 |
| 게시글 | `GET /api/posts` | - | 게시글 목록 |

전체 API 문서: [API_ENDPOINTS.md](./API_ENDPOINTS.md)

## 🧪 테스트

### 전체 테스트 실행
```bash
./gradlew test
```

### 테스트 커버리지
- ✅ **71/71 테스트 통과** (100%)
- Unit Tests: Service 레이어
- Integration Tests: 모듈 간 통신
- Architecture Tests: Spring Modulith 규칙

### 주요 테스트
```bash
# 아키텍처 검증
./gradlew test --tests ArchitectureTest

# 통합 테스트
./gradlew test --tests OrderIntegrationTest

# 특정 모듈 테스트
./gradlew test --tests "com.vibe.space.user.*"
```

## 📊 모니터링

### Spring Boot Actuator

```bash
# Health Check
curl http://localhost:8081/actuator/health

# Metrics
curl http://localhost:8081/actuator/metrics

# Spring Modulith 모듈 구조
curl http://localhost:8081/actuator/modulith
```

전체 엔드포인트: http://localhost:8081/actuator

**참고**: Spring Modulith는 이벤트 발행 정보를 위한 actuator 엔드포인트를 제공하지 않습니다.
대신 `CompletedEventPublications` 및 `IncompleteEventPublications` API를 사용하여 프로그래밍 방식으로 접근할 수 있습니다.

## 🔧 설정

### 환경 변수

| 변수 | 기본값 | 설명 |
|------|--------|------|
| `JWT_SECRET` | (기본값 있음) | JWT 서명 비밀키 (512비트 이상) |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/vibespace` | DB 연결 URL |
| `SPRING_DATASOURCE_USERNAME` | `admin` | DB 사용자명 |
| `SPRING_DATASOURCE_PASSWORD` | `dosel2` | DB 비밀번호 |

### 프로파일

- `local`: 로컬 개발 환경
- `test`: 테스트 환경 (H2 인메모리 DB)

```bash
# 프로파일 지정 실행
./gradlew bootRun --args='--spring.profiles.active=local'
```

## 📁 프로젝트 구조

```
src/
├── main/
│   ├── kotlin/com/vibe/space/
│   │   ├── user/
│   │   │   ├── api/              # 공개 API
│   │   │   ├── internal/         # 내부 구현
│   │   │   ├── security/         # 보안 설정
│   │   │   ├── auth/             # 인증 로직
│   │   │   └── web/              # REST 컨트롤러
│   │   ├── catalog/
│   │   ├── order/
│   │   ├── community/
│   │   ├── creator/
│   │   └── config/
│   └── resources/
│       ├── application.yml
│       ├── application-local.yml
│       └── db/migration/         # Flyway 마이그레이션
└── test/
    └── kotlin/com/vibe/space/
```

## 🛠️ 기술 스택

### 백엔드
- **Spring Boot 3.4.1**: 기본 프레임워크
- **Spring Modulith 1.3.0**: 모듈형 아키텍처
- **Spring Security**: JWT 인증/인가
- **Kotlin 1.9**: 주 프로그래밍 언어

### 데이터베이스
- **PostgreSQL 18+**: 운영 데이터베이스
- **H2**: 테스트용 인메모리 DB
- **Flyway**: 데이터베이스 마이그레이션

### 문서화
- **SpringDoc OpenAPI 3**: Swagger/OpenAPI 문서 자동 생성
- **PlantUML**: 모듈 다이어그램 생성

### 빌드
- **Gradle 8**: 빌드 도구
- **Kotlin DSL**: Gradle 빌드 스크립트

## 📖 추가 문서

- [리팩토링 요약](./REFACTORING_SUMMARY.md) - Spring Modulith 구조 개선 내역
- [API 엔드포인트](./API_ENDPOINTS.md) - 전체 API 상세 문서
- [모듈 간 통신 가이드](./MODULE_COMMUNICATION_GUIDE.md) - Spring Modulith 모듈 간 통신 방법

## 🤝 기여

이 프로젝트는 학습 및 포트폴리오 목적으로 개발되었습니다.

## 📝 라이선스

MIT License

## 👨‍💻 개발자

Vibe Space Team

---

## 📝 변경 이력

### v1.1.0 (2026-01-06)
- User API 필드명 변경 (프로필 화면 용어 통일)
  - `fullName` → `nickname`
  - `avatarUrl` → `profileImageUrl`
  - `bio` → `introduction`
- JWT 토큰 만료 시간 변경 (24시간 → 10분)
- PasswordEncoder를 사용한 비밀번호 변경 기능 개선
- 업로드 파일 접근 권한 개선 (`/uploads/**` 공개)

### v1.0.0 (2025-12-24)
- 초기 릴리즈

---

**버전**: 1.1.0
**마지막 업데이트**: 2026-01-06
