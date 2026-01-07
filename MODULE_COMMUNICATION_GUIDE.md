# Spring Modulith 모듈 간 통신 가이드

**작성일**: 2025-12-29
**프로젝트**: Vibe Space API
**Spring Modulith 버전**: 1.3.0

---

## 📖 목차

1. [개요](#개요)
2. [통신 방식 비교](#통신-방식-비교)
3. [방법 1: 동기 방식 (직접 호출)](#방법-1-동기-방식-직접-호출)
4. [방법 2: 비동기 방식 (이벤트 기반)](#방법-2-비동기-방식-이벤트-기반)
5. [현재 프로젝트 구조](#현재-프로젝트-구조)
6. [실전 예제](#실전-예제)
7. [모범 사례](#모범-사례)
8. [주의사항](#주의사항)

---

## 개요

Spring Modulith에서 모듈 간 통신은 **느슨한 결합(Loose Coupling)**과 **높은 응집도(High Cohesion)**를 유지하면서 이루어져야 합니다.

### 핵심 원칙

✅ **허용됨**
- `api` 패키지의 Service 인터페이스 주입
- `api/dto` 패키지의 DTO 사용
- `api/events` 패키지의 이벤트 발행/수신

❌ **금지됨**
- `internal` 패키지의 Repository 직접 접근
- `internal` 패키지의 Domain Entity 직접 사용
- 다른 모듈의 `internal` 패키지 참조

---

## 통신 방식 비교

| 특징 | 동기 (직접 호출) | 비동기 (이벤트) |
|------|----------------|----------------|
| **결합도** | 높음 | 낮음 ⭐ |
| **응답 속도** | 즉시 | 지연됨 |
| **일관성** | Strong Consistency | Eventual Consistency |
| **트랜잭션** | 같은 트랜잭션 | 별도 트랜잭션 |
| **확장성** | 제한적 | 높음 ⭐ |
| **에러 처리** | 직접 처리 필요 | 재시도 가능 ⭐ |
| **MSA 전환** | 어려움 | 쉬움 ⭐ |
| **추천도** | 제한적 사용 | 권장 ⭐⭐⭐ |

### 선택 가이드

#### 동기 방식을 사용해야 할 때
- 즉시 결과가 필요할 때 (예: 결제 전 재고 확인)
- 트랜잭션 내에서 다른 모듈의 데이터 조회가 필요할 때
- 강한 일관성(Strong Consistency)이 필수일 때

#### 비동기 방식을 사용해야 할 때 (권장)
- 모듈 간 결합도를 낮추고 싶을 때
- 비동기 처리가 가능할 때
- 최종 일관성(Eventual Consistency)으로 충분할 때
- 여러 모듈이 동일한 이벤트에 반응해야 할 때

---

## 방법 1: 동기 방식 (직접 호출)

### 1.1 개념

다른 모듈의 공개 API(`api` 패키지의 Service 인터페이스)를 직접 주입받아 호출하는 방식입니다.

### 1.2 구현 단계

#### Step 1: 호출할 Service 인터페이스 정의 (대상 모듈)

```kotlin
// catalog/api/ProductService.kt
package com.vibe.space.catalog.api

interface ProductService {
    fun getProductById(id: Long): ProductResponse?
    fun updateSalesCount(productId: Long, quantity: Int)
    fun updateAverageRating(productId: Long, rating: Double)
    // ... 기타 메서드
}
```

#### Step 2: Service 주입 및 호출 (호출하는 모듈)

```kotlin
// order/events/OrderEventHandler.kt
package com.vibe.space.order.events

import com.vibe.space.catalog.api.ProductService
import com.vibe.space.creator.api.CreatorService
import org.springframework.stereotype.Component

@Component
class OrderEventHandler(
    // ✅ Catalog 모듈의 공개 API 주입
    private val productService: ProductService,
    // ✅ Creator 모듈의 공개 API 주입
    private val creatorService: CreatorService
) {

    @ApplicationModuleListener
    fun handleOrderCompleted(event: OrderCompletedEvent) {
        event.items.forEach { item ->
            // ✅ Catalog 모듈의 Service 직접 호출
            productService.updateSalesCount(item.productId, item.quantity)

            // ✅ Creator 모듈의 Service 직접 호출
            item.creatorId?.let { creatorId ->
                creatorService.recordSale(creatorId, item.quantity)
            }
        }
    }
}
```

### 1.3 현재 프로젝트 예제

**Order 모듈 → Catalog/Creator 모듈 호출**

위치: `order/events/OrderEventHandler.kt`

```kotlin
@Component
class OrderEventHandler(
    private val productService: ProductService,  // Catalog 모듈
    private val creatorService: CreatorService   // Creator 모듈
) {
    @ApplicationModuleListener
    fun handleOrderCompleted(event: OrderCompletedEvent) {
        event.items.forEach { item ->
            productService.updateSalesCount(item.productId, item.quantity)
            item.creatorId?.let {
                creatorService.recordSale(it, item.quantity)
            }
        }
    }
}
```

---

## 방법 2: 비동기 방식 (이벤트 기반) ⭐ 권장

### 2.1 개념

모듈 간 직접 호출 대신 **도메인 이벤트**를 발행하고, 관심 있는 모듈이 이벤트를 구독하여 처리하는 방식입니다.

Spring Modulith는 **Transactional Outbox 패턴**을 자동으로 제공하여 이벤트의 신뢰성을 보장합니다.

### 2.2 구현 단계

#### Step 1: 이벤트 클래스 정의

이벤트는 `api/events` 패키지에 위치해야 합니다.

```kotlin
// order/api/events/OrderEvents.kt
package com.vibe.space.order.api.events

import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * 주문 완료 이벤트
 * @since 1.0
 */
data class OrderCompletedEvent(
    val orderId: Long,
    val userId: Long,
    val orderNumber: String,
    val items: List<OrderItemInfo>,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"  // 이벤트 버전 관리
)

/**
 * 주문 아이템 정보
 * 이벤트 처리 시 필요한 모든 정보를 포함하여 추가 조회를 방지합니다.
 */
data class OrderItemInfo(
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val creatorId: Long?  // 크리에이터 판매량 업데이트에 필요
)
```

#### Step 2: 이벤트 발행

비즈니스 로직 실행 후 `ApplicationEventPublisher`를 사용하여 이벤트를 발행합니다.

```kotlin
// order/internal/service/OrderServiceImpl.kt
package com.vibe.space.order.internal.service

import com.vibe.space.order.api.OrderService
import com.vibe.space.order.api.OrderStatus
import com.vibe.space.order.api.events.OrderCompletedEvent
import com.vibe.space.order.api.events.OrderItemInfo
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
internal class OrderServiceImpl(
    private val orderRepository: OrderRepository,
    private val events: ApplicationEventPublisher  // 주입
) : OrderService {

    @Transactional
    override fun updateOrderStatus(id: Long, newStatus: OrderStatus): OrderResponse? {
        val order = orderRepository.findById(id).orElse(null) ?: return null
        val previousStatus = order.status

        order.status = newStatus

        // 상태별 타임스탬프 업데이트
        when (newStatus) {
            OrderStatus.PAID -> order.paidAt = LocalDateTime.now()
            OrderStatus.COMPLETED -> order.completedAt = LocalDateTime.now()
            else -> {}
        }

        val updatedOrder = orderRepository.save(order)

        // ✅ 주문 완료 이벤트 발행
        if (newStatus == OrderStatus.COMPLETED) {
            events.publishEvent(
                OrderCompletedEvent(
                    orderId = updatedOrder.id!!,
                    userId = updatedOrder.userId,
                    orderNumber = updatedOrder.orderNumber,
                    items = updatedOrder.items.map {
                        OrderItemInfo(
                            productId = it.productId,
                            productName = it.productName,
                            quantity = it.quantity,
                            creatorId = it.creatorId
                        )
                    }
                )
            )
        }

        return updatedOrder.toResponse()
    }
}
```

#### Step 3: 이벤트 핸들러 작성

이벤트 핸들러는 `internal` 패키지 외부 또는 별도의 `events` 패키지에 위치해야 합니다.

```kotlin
// catalog/internal/event/ProductEventHandler.kt
package com.vibe.space.catalog.internal.event

import com.vibe.space.catalog.internal.repository.ProductRepository
import com.vibe.space.order.api.events.OrderCompletedEvent
import org.springframework.modulith.events.ApplicationModuleListener
import org.springframework.stereotype.Component

@Component
class ProductEventHandler(
    private val productRepository: ProductRepository
) {

    /**
     * 주문 완료 시 제품 판매량 업데이트
     *
     * @ApplicationModuleListener: Spring Modulith의 이벤트 리스너
     * - Transactional Outbox 패턴 자동 적용
     * - 이벤트 실패 시 자동 재시도
     */
    @ApplicationModuleListener
    fun handleOrderCompleted(event: OrderCompletedEvent) {
        event.items.forEach { item ->
            val product = productRepository.findById(item.productId)
                .orElse(null) ?: return@forEach

            // 제품 판매량 증가
            product.incrementSalesCount(item.quantity)
            productRepository.save(product)
        }
    }
}
```

### 2.3 Transactional Outbox 패턴

Spring Modulith가 자동으로 제공하는 기능:

1. **이벤트 영속화**: 이벤트가 데이터베이스에 저장됨 (JPA 사용)
2. **트랜잭션 보장**: 비즈니스 트랜잭션 커밋 후에만 이벤트 발행
3. **실패 시 재시도**: 이벤트 처리 실패 시 자동으로 재시도
4. **순서 보장**: 이벤트가 발행된 순서대로 처리

**데이터베이스 테이블**:
```sql
-- Spring Modulith가 자동 생성
CREATE TABLE event_publication (
    id uuid NOT NULL PRIMARY KEY,
    listener_id VARCHAR(255),
    event_type VARCHAR(255),
    serialized_event VARCHAR(255),
    publication_date TIMESTAMP,
    completion_date TIMESTAMP
);
```

---

## 현재 프로젝트 구조

### 모듈 의존성 다이어그램

```
┌─────────────┐
│   Order     │───┐
│             │   │ 직접 호출 (동기)
└─────────────┘   │
       │          ▼
       │     ┌──────────┐
       │     │ Catalog  │
       │     └──────────┘
       │          ▲
       │          │ 이벤트 (비동기)
       ▼          │
┌─────────────┐  │
│   Creator   │  │
└─────────────┘  │
                 │
          ┌──────────────┐
          │  Community   │
          └──────────────┘
```

### 모듈별 주요 이벤트

| 모듈 | 발행 이벤트 | 처리하는 모듈 |
|------|-----------|-------------|
| **Order** | `OrderCreatedEvent` | - |
| **Order** | `OrderCompletedEvent` | Catalog, Creator |
| **Order** | `OrderStatusChangedEvent` | - |
| **User** | `UserCreatedEvent` | - |
| **User** | `UserDeletedEvent` | Order |
| **Community** | `ReviewCreatedEvent` | Catalog |

---

## 실전 예제

### 예제 1: Review 작성 시 Product 평균 평점 업데이트

#### 요구사항
리뷰가 작성되면 해당 제품의 평균 평점을 자동으로 업데이트해야 합니다.

#### 구현 (비동기 방식 - 권장)

**Step 1: 이벤트 정의**

```kotlin
// community/api/events/CommunityEvents.kt
package com.vibe.space.community.api.events

import java.time.LocalDateTime

data class ReviewCreatedEvent(
    val reviewId: Long,
    val productId: Long,
    val userId: Long,
    val rating: Int,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)
```

**Step 2: 이벤트 발행 (Community 모듈)**

```kotlin
// community/internal/service/ReviewServiceImpl.kt
package com.vibe.space.community.internal.service

import com.vibe.space.community.api.ReviewService
import com.vibe.space.community.api.events.ReviewCreatedEvent
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
internal class ReviewServiceImpl(
    private val reviewRepository: ReviewRepository,
    private val events: ApplicationEventPublisher
) : ReviewService {

    @Transactional
    override fun createReview(
        productId: Long,
        userId: Long,
        rating: Int,
        content: String
    ): ReviewResponse {
        // 리뷰 저장
        val review = Review(
            productId = productId,
            userId = userId,
            rating = rating,
            content = content
        )
        val saved = reviewRepository.save(review)

        // ✅ 이벤트 발행
        events.publishEvent(
            ReviewCreatedEvent(
                reviewId = saved.id!!,
                productId = saved.productId,
                userId = saved.userId,
                rating = saved.rating
            )
        )

        return saved.toResponse()
    }
}
```

**Step 3: 이벤트 핸들러 (Catalog 모듈)**

```kotlin
// catalog/internal/event/ProductEventHandler.kt
package com.vibe.space.catalog.internal.event

import com.vibe.space.catalog.internal.repository.ProductRepository
import com.vibe.space.community.api.events.ReviewCreatedEvent
import com.vibe.space.community.internal.repository.ReviewRepository
import org.springframework.modulith.events.ApplicationModuleListener
import org.springframework.stereotype.Component

@Component
class ProductEventHandler(
    private val productRepository: ProductRepository,
    private val reviewRepository: ReviewRepository
) {

    @ApplicationModuleListener
    fun handleReviewCreated(event: ReviewCreatedEvent) {
        // 해당 제품의 평균 평점 재계산
        val avgRating = reviewRepository
            .getAverageRatingByProductId(event.productId)

        val product = productRepository
            .findById(event.productId)
            .orElse(null) ?: return

        // 평균 평점 업데이트
        product.rating = avgRating
        productRepository.save(product)
    }
}
```

### 예제 2: 사용자 삭제 시 관련 주문 익명화

#### 요구사항
사용자가 탈퇴하면 해당 사용자의 모든 주문 정보를 익명화해야 합니다.

#### 구현

**Step 1: 이벤트 정의**

```kotlin
// user/api/events/UserEvents.kt
package com.vibe.space.user.api.events

import java.time.LocalDateTime

data class UserDeletedEvent(
    val userId: Long,
    val email: String,
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"
)
```

**Step 2: 이벤트 발행 (User 모듈)**

```kotlin
// user/internal/service/UserServiceImpl.kt
@Transactional
override fun softDeleteUser(id: Long): Boolean {
    val user = userRepository.findById(id).orElse(null) ?: return false

    user.active = false
    user.deletedAt = LocalDateTime.now()
    userRepository.save(user)

    // ✅ 사용자 삭제 이벤트 발행
    events.publishEvent(
        UserDeletedEvent(
            userId = user.id!!,
            email = user.email
        )
    )

    return true
}
```

**Step 3: 이벤트 핸들러 (Order 모듈)**

```kotlin
// order/events/OrderEventHandler.kt
@ApplicationModuleListener
fun handleUserDeleted(event: UserDeletedEvent) {
    val orders = orderRepository.findByUserId(event.userId)

    orders.forEach { order ->
        // 주문 정보 익명화
        order.anonymize()
        orderRepository.save(order)
    }
}
```

---

## 모범 사례

### 1. 이벤트에 필요한 모든 정보 포함

❌ **나쁜 예**: 최소 정보만 포함
```kotlin
data class OrderCompletedEvent(
    val orderId: Long
)
```

✅ **좋은 예**: 필요한 모든 정보 포함 (추가 조회 불필요)
```kotlin
data class OrderCompletedEvent(
    val orderId: Long,
    val userId: Long,
    val orderNumber: String,
    val items: List<OrderItemInfo>,  // 아이템 정보 포함
    val total: BigDecimal,
    val occurredAt: LocalDateTime
)
```

**이유**: 이벤트 핸들러에서 추가 조회를 하지 않아도 되므로 성능이 향상되고 모듈 간 결합도가 낮아집니다.

### 2. 이벤트 버전 관리

```kotlin
data class OrderCreatedEvent(
    val orderId: Long,
    val userId: Long,
    // ... 기타 필드
    val occurredAt: LocalDateTime = LocalDateTime.now(),
    val eventVersion: String = "1.0"  // ✅ 버전 추가
)
```

**이유**:
- 이벤트 구조 변경 시 하위 호환성 유지
- MSA 전환 시 이벤트 버전별 처리 가능

### 3. 명확한 이벤트 네이밍

- 과거형 사용: `OrderCreated`, `UserDeleted` (이미 발생한 사실)
- 도메인 용어 사용: 비즈니스 도메인에서 사용하는 명확한 용어
- 구체적인 이름: `OrderStatusChanged` (O), `OrderUpdated` (X)

### 4. 이벤트 핸들러는 멱등성(Idempotent) 유지

```kotlin
@ApplicationModuleListener
fun handleOrderCompleted(event: OrderCompletedEvent) {
    // ✅ 멱등성 보장: 이미 처리된 이벤트는 스킵
    val product = productRepository.findById(event.productId).orElse(null)
        ?: return  // 제품이 없으면 스킵

    // 이미 처리된 경우 체크 (선택사항)
    if (product.salesCount >= expectedSalesCount) {
        return
    }

    product.incrementSalesCount(event.quantity)
    productRepository.save(product)
}
```

**이유**: 이벤트가 재시도될 수 있으므로 중복 처리를 방지해야 합니다.

### 5. 이벤트 핸들러 위치

```
✅ 권장:
order/
  ├── events/
  │   └── OrderEventHandler.kt    (다른 모듈 의존 가능)
  ├── api/
  └── internal/

❌ 비권장:
order/
  └── internal/
      └── event/
          └── OrderEventHandler.kt  (다른 모듈 의존 시 Spring Modulith 규칙 위반)
```

**이유**: Spring Modulith는 internal 패키지에서 다른 모듈을 의존하는 것을 금지합니다.

---

## 주의사항

### 1. Internal 패키지 접근 금지

```kotlin
// ❌ 금지: 다른 모듈의 Repository 직접 접근
@Component
class OrderService(
    private val productRepository: ProductRepository  // Catalog 모듈의 Repository
) {
    // ...
}

// ✅ 허용: api 패키지의 Service 사용
@Component
class OrderService(
    private val productService: ProductService  // Catalog 모듈의 공개 API
) {
    // ...
}
```

### 2. 순환 의존성 방지

```
❌ 잘못된 설계:
Order → Catalog → Order (순환)

✅ 올바른 설계:
Order → Catalog (단방향)
Order ← Catalog (이벤트로 역방향)
```

**해결 방법**: 이벤트를 사용하여 역방향 통신

### 3. 트랜잭션 경계 이해

```kotlin
// ⚠️ 주의: 이벤트 핸들러는 별도 트랜잭션에서 실행됨
@Transactional
fun createOrder() {
    val order = orderRepository.save(order)

    // 이벤트 발행 (트랜잭션 커밋 후 발행됨)
    events.publishEvent(OrderCreatedEvent(...))

    // 여기서 예외 발생 시 이벤트는 발행되지 않음 ✅
    throw RuntimeException()
}
```

### 4. 이벤트 처리 실패 시나리오

Spring Modulith는 이벤트 처리 실패 시 자동으로 재시도하지만, 계속 실패하면 다음 이벤트를 처리하지 못합니다.

**대응 방법**:
- 이벤트 핸들러에서 try-catch로 예외 처리
- Dead Letter Queue (DLQ) 패턴 고려
- 관리자 알림 구현

---

## 체크리스트

새로운 모듈 간 통신을 추가할 때 다음을 확인하세요:

### 이벤트 방식 선택 시
- [ ] 이벤트 클래스가 `api/events` 패키지에 있는가?
- [ ] 이벤트에 필요한 모든 정보가 포함되어 있는가?
- [ ] `eventVersion` 필드가 있는가?
- [ ] 이벤트 이름이 과거형인가?
- [ ] `ApplicationEventPublisher`를 사용하여 발행하는가?
- [ ] `@ApplicationModuleListener`를 사용하는가?
- [ ] 이벤트 핸들러가 멱등성을 보장하는가?
- [ ] 이벤트 핸들러가 `internal` 패키지 외부에 있는가?

### 직접 호출 방식 선택 시
- [ ] 정말 동기 호출이 필요한가? (이벤트로 대체 가능한가?)
- [ ] 다른 모듈의 `api` 패키지 Service를 주입하는가?
- [ ] `internal` 패키지를 참조하지 않는가?

---

## 추가 자료

### Spring Modulith 공식 문서
- [Working with Application Events](https://docs.spring.io/spring-modulith/reference/events.html)
- [Production-ready Features](https://docs.spring.io/spring-modulith/reference/production-ready.html)

### 프로젝트 문서
- [REFACTORING_SUMMARY.md](./REFACTORING_SUMMARY.md) - 리팩토링 히스토리
- [README.md](./README.md) - 프로젝트 개요
- [API_ENDPOINTS.md](./API_ENDPOINTS.md) - API 문서

---

## 변경 이력

| 날짜 | 버전 | 내용 |
|------|------|------|
| 2025-12-29 | 1.0 | 초안 작성 |

---

**작성자**: Vibe Space Team
**문의**: 프로젝트 이슈 트래커 사용
