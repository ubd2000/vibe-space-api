# 더미 데이터 생성 가이드

## 📝 개요

`DummyDataGeneratorTest`는 모든 테이블에 더미 데이터를 자동으로 생성하는 테스트 코드입니다.
[DataFaker](https://www.datafaker.net/) 라이브러리를 사용하여 한국어 이름, 주소, 문장 등 현실적인 더미 데이터를 생성합니다.

## 🎯 생성되는 데이터

| 테이블 | 생성 개수 | 설명 |
|--------|----------|------|
| **users** | 30명 | ADMIN(2), MODERATOR(3), CREATOR(10), CUSTOMER(15) |
| **creators** | 10명 | 사용자 중 10명을 크리에이터로 등록, 일부는 인증됨 |
| **categories** | 9개 | 3개의 최상위 카테고리, 각각 2개의 하위 카테고리 |
| **products** | 50개 | 각 크리에이터당 5개의 상품 |
| **cart_items** | ~90개 | 각 사용자당 평균 3개 |
| **orders** | ~45개 | 사용자 15명이 각각 1-3개 주문, 다양한 상태 |
| **order_items** | ~90개 | 각 주문당 평균 2개 |
| **posts** | 20개 | 5개 카테고리에 분산, 조회수/좋아요 랜덤 |
| **comments** | ~60개 | 각 게시글당 평균 3개, 대댓글 포함 |
| **reviews** | ~100개 | 각 상품당 평균 2개, 1-5점 랜덤 |

## 🚀 사용 방법

### 1. 테스트 활성화

`DummyDataGeneratorTest.kt` 파일을 열고 `@Disabled` 어노테이션을 제거하거나 주석 처리합니다:

```kotlin
// @Disabled("더미 데이터 생성이 필요할 때만 실행하세요")  // 이 줄을 주석 처리
class DummyDataGeneratorTest {
```

### 2. PostgreSQL 설정 (중요!)

테스트는 기본적으로 H2 인메모리 데이터베이스를 사용합니다.
**실제 PostgreSQL에 데이터를 넣으려면** `application-test.yml` 설정을 변경해야 합니다:

```yaml
# src/test/resources/application-test.yml
spring:
  datasource:
    # H2 대신 PostgreSQL 사용
    url: jdbc:postgresql://localhost:5432/vibespace
    username: admin
    password: dosel2
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: validate  # none 또는 validate 사용
```

### 3. 테스트 실행

#### IDE에서 실행
- IntelliJ IDEA: 테스트 클래스 우클릭 → Run 'DummyDataGeneratorTest'
- 또는 테스트 메서드 옆 실행 버튼 클릭

#### Gradle로 실행
```bash
./gradlew.bat test --tests "DummyDataGeneratorTest"
```

### 4. 결과 확인

테스트가 성공하면 다음과 같은 로그가 출력됩니다:

```
==================================================
더미 데이터 생성 시작
==================================================
✓ 사용자 30명 생성 완료
✓ 크리에이터 10명 생성 완료
✓ 카테고리 9개 생성 완료
✓ 상품 50개 생성 완료
✓ 장바구니 아이템 90개 생성 완료
✓ 주문 45개 생성 완료
✓ 게시글 20개 생성 완료
✓ 댓글 60개 생성 완료
✓ 리뷰 100개 생성 완료
==================================================
더미 데이터 생성 완료!
==================================================
```

## 📊 생성되는 데이터 예시

### 사용자
- 이메일: `username123@example.com`
- 사용자명: `user_name456`
- 비밀번호: `password123` (암호화됨)
- 역할: ADMIN, MODERATOR, CREATOR, CUSTOMER

### 상품
- 이름: DataFaker 기반 상품명
- 가격: 10,000 ~ 100,000원 랜덤
- 재고: 0 ~ 100개 랜덤
- 카테고리: 9개 중 랜덤 선택

### 주문
- 주문 번호: 자동 생성
- 상태: PENDING, PAID, COMPLETED, CANCELLED 중 랜덤
- 주문 항목: 1-3개 랜덤

### 게시글
- 제목: Lorem Ipsum 기반 문장
- 내용: 5개 단락
- 카테고리: 공지사항, 자유게시판, 질문답변, 팁&노하우, 작품소개
- 조회수/좋아요: 0-100 랜덤

## ⚠️ 주의사항

1. **기존 데이터 삭제 여부**
   - 테스트는 기존 데이터를 삭제하지 않고 추가만 합니다
   - 기존 데이터를 삭제하려면 데이터베이스를 직접 초기화하세요

2. **외래 키 제약**
   - 테스트는 올바른 순서로 데이터를 생성하므로 외래 키 제약 위반이 발생하지 않습니다

3. **트랜잭션**
   - `@Transactional` 어노테이션이 있으므로, 테스트 실패 시 롤백됩니다
   - 데이터를 영구적으로 저장하려면 `@Transactional`을 제거하거나 `@Commit` 추가

4. **반복 실행**
   - 같은 테스트를 여러 번 실행하면 데이터가 계속 추가됩니다
   - 이메일/사용자명 중복 방지를 위해 타임스탬프를 사용합니다

## 🛠️ 커스터마이징

### 데이터 개수 조절

```kotlin
// 사용자 수 변경 (30명 → 50명)
val users = createUsers(50)

// 크리에이터 수 변경 (10명 → 20명)
val creators = createCreators(users.take(20))

// 게시글 수 변경 (20개 → 50개)
repeat(50) { /* ... */ }
```

### 특정 데이터만 생성

주석 처리로 필요한 부분만 실행:

```kotlin
@Test
fun `사용자와 크리에이터만 생성`() {
    val users = createUsers(30)
    val creators = createCreators(users.take(10))
    // 나머지는 주석 처리
}
```

### 한국어 데이터

DataFaker는 한국어를 지원합니다:

```kotlin
private val faker = Faker(Locale.KOREAN)

// 한국어 이름
val name = faker.name().fullName()  // "김철수"

// 한국어 주소
val address = faker.address().city()  // "서울특별시"
```

## 📚 DataFaker 참고

더 많은 데이터 타입과 옵션은 [DataFaker 공식 문서](https://www.datafaker.net/)를 참조하세요.

## 🔧 문제 해결

### 컴파일 에러
```bash
# 의존성 다운로드 및 재컴파일
./gradlew.bat clean compileTestKotlin
```

### 테스트 실패
- 로그를 확인하여 어느 단계에서 실패했는지 확인
- 데이터베이스 연결 설정 확인
- 외래 키 제약 조건 확인

### 데이터가 보이지 않음
- `application-test.yml`에서 PostgreSQL 설정 확인
- `@Transactional` 제거 또는 `@Commit` 추가
- 데이터베이스에 직접 접속하여 확인

## 💡 팁

1. **개발 환경에서만 사용하세요** - 프로덕션 데이터베이스에서는 절대 실행하지 마세요
2. **Docker로 실행** - `docker-compose up`으로 PostgreSQL을 실행한 후 테스트
3. **데이터 확인** - Swagger UI (`http://localhost:8081/swagger-ui.html`)에서 API를 통해 데이터 확인
4. **성능 테스트** - 대량의 데이터로 성능 테스트를 할 때 유용합니다
