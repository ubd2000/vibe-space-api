package com.vibe.space

import com.vibe.space.catalog.api.CategoryService
import com.vibe.space.catalog.api.ProductService
import com.vibe.space.catalog.internal.domain.Category
import com.vibe.space.catalog.internal.repository.CategoryRepository
import com.vibe.space.community.api.CommentService
import com.vibe.space.community.api.PostService
import com.vibe.space.community.api.ReviewService
import com.vibe.space.creator.api.CreatorService
import com.vibe.space.order.api.CartService
import com.vibe.space.order.api.OrderService
import com.vibe.space.order.api.OrderStatus
import com.vibe.space.order.api.dto.OrderItemData
import com.vibe.space.user.api.UserRole
import com.vibe.space.user.api.UserService
import net.datafaker.Faker
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.annotation.Commit
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.*

/**
 * 더미 데이터 생성 테스트
 *
 * 이 테스트는 모든 테이블에 더미 데이터를 생성합니다.
 * @Disabled를 제거하고 실행하면 데이터가 생성됩니다.
 *
 * 사용법:
 * 1. @Disabled 어노테이션 제거
 * 2. 테스트 실행
 * 3. application-test.yml에서 H2 대신 PostgreSQL 설정 사용
 */
@SpringBootTest
@ActiveProfiles("test")
//@Disabled("더미 데이터 생성이 필요할 때만 실행하세요")
class DummyDataGeneratorTest {

    @Autowired
    private lateinit var userService: UserService

    @Autowired
    private lateinit var creatorService: CreatorService

    @Autowired
    private lateinit var categoryRepository: CategoryRepository

    @Autowired
    private lateinit var productService: ProductService

    @Autowired
    private lateinit var orderService: OrderService

    @Autowired
    private lateinit var cartService: CartService

    @Autowired
    private lateinit var postService: PostService

    @Autowired
    private lateinit var commentService: CommentService

    @Autowired
    private lateinit var reviewService: ReviewService

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    private val faker = Faker(Locale.KOREAN)
    private val random = Random()

    @Test
    @Transactional
    @Commit  // 테스트 후 데이터를 롤백하지 않고 저장
    fun `모든 테이블에 더미 데이터 생성`() {
        println("=".repeat(50))
        println("더미 데이터 생성 시작")
        println("=".repeat(50))

        // 1. 사용자 생성 (30명)
        val users = createUsers(30)
        println("✓ 사용자 ${users.size}명 생성 완료")

        // 2. 크리에이터 생성 (사용자 중 10명)
        val creators = createCreators(users.take(10))
        println("✓ 크리에이터 ${creators.size}명 생성 완료")

        // 3. 카테고리 생성
        val categories = createCategories()
        println("✓ 카테고리 ${categories.size}개 생성 완료")

        // 4. 상품 생성 (각 크리에이터당 5개)
        val products = createProducts(creators, categories)
        println("✓ 상품 ${products.size}개 생성 완료")

        // 5. 장바구니 아이템 생성 (각 사용자당 3개)
        val cartItems = createCartItems(users, products)
        println("✓ 장바구니 아이템 ${cartItems}개 생성 완료")

        // 6. 주문 생성 (사용자 중 15명이 주문)
        val orders = createOrders(users.take(15), products)
        println("✓ 주문 ${orders.size}개 생성 완료")

        // 7. 게시글 생성 (20개)
        val posts = createPosts(users)
        println("✓ 게시글 ${posts.size}개 생성 완료")

        // 8. 댓글 생성 (게시글당 평균 3개)
        val comments = createComments(users, posts)
        println("✓ 댓글 ${comments}개 생성 완료")

        // 9. 리뷰 생성 (상품당 평균 2개)
        val reviews = createReviews(users, products)
        println("✓ 리뷰 ${reviews}개 생성 완료")

        println("=".repeat(50))
        println("더미 데이터 생성 완료!")
        println("=".repeat(50))
    }

    /**
     * 사용자 생성
     */
    private fun createUsers(count: Int): List<Long> {
        val userIds = mutableListOf<Long>()

        repeat(count) { i ->
            val email = "${faker.internet().username()}${i}@example.com"
            val username = "${faker.name().username()}${i}"
            val password = passwordEncoder.encode("password123")

            val role = when {
                i < 2 -> UserRole.ADMIN
                i < 5 -> UserRole.MODERATOR
                i < 15 -> UserRole.CREATOR
                else -> UserRole.CUSTOMER
            }

            val user = userService.createUser(
                email = email,
                username = username,
                passwordHash = password,
                nickname = faker.name().fullName(),
                role = role
            )
            userIds.add(user.id)
        }

        return userIds
    }

    /**
     * 크리에이터 생성
     */
    private fun createCreators(userIds: List<Long>): List<Long> {
        val creatorIds = mutableListOf<Long>()

        userIds.forEach { userId ->
            val creator = creatorService.createCreator(
                userId = userId,
                displayName = faker.name().fullName(),
                description = faker.lorem().paragraph()
            )
            creatorIds.add(creator.id)

            // 일부 크리에이터는 인증 처리
            if (random.nextBoolean()) {
                creatorService.verifyCreator(creator.id)
            }
        }

        return creatorIds
    }

    /**
     * 카테고리 생성
     */
    private fun createCategories(): List<Category> {
        val categories = listOf(
            Category(name = "디지털 아트", slug = "digital-art", description = "디지털 아트워크 및 일러스트", level = 1, displayOrder = 1),
            Category(name = "일러스트", slug = "illustration", description = "손그림 및 디지털 일러스트", level = 2, displayOrder = 1),
            Category(name = "3D 모델링", slug = "3d-modeling", description = "3D 모델 및 애니메이션", level = 2, displayOrder = 2),
            Category(name = "음악", slug = "music", description = "음악 및 사운드 트랙", level = 1, displayOrder = 2),
            Category(name = "배경음악", slug = "bgm", description = "게임 및 영상용 배경음악", level = 2, displayOrder = 1),
            Category(name = "효과음", slug = "sfx", description = "다양한 효과음", level = 2, displayOrder = 2),
            Category(name = "글쓰기", slug = "writing", description = "소설, 시나리오 등", level = 1, displayOrder = 3),
            Category(name = "웹소설", slug = "web-novel", description = "웹소설 및 단편 소설", level = 2, displayOrder = 1),
            Category(name = "시나리오", slug = "scenario", description = "영화 및 게임 시나리오", level = 2, displayOrder = 2)
        )

        return categoryRepository.saveAll(categories)
    }

    /**
     * 상품 생성
     */
    private fun createProducts(creatorIds: List<Long>, categories: List<Category>): List<Long> {
        val productIds = mutableListOf<Long>()

        creatorIds.forEach { creatorId ->
            repeat(5) {
                val category = categories.random()
                val price = BigDecimal(random.nextInt(10000, 100000))
                val hasDiscount = random.nextBoolean()

                val product = productService.createProduct(
                    name = faker.commerce().productName(),
                    description = faker.lorem().paragraph(3),
                    price = price,
                    stock = random.nextInt(0, 100)
                )

                productIds.add(product.id)
            }
        }

        return productIds
    }

    /**
     * 장바구니 아이템 생성
     */
    private fun createCartItems(userIds: List<Long>, productIds: List<Long>): Int {
        var count = 0

        userIds.forEach { userId ->
            // 각 사용자당 랜덤하게 1-5개 상품 장바구니에 추가
            val itemCount = random.nextInt(1, 6)
            val selectedProducts = productIds.shuffled().take(itemCount)

            selectedProducts.forEach { productId ->
                cartService.addToCart(
                    userId = userId,
                    productId = productId,
                    quantity = random.nextInt(1, 4)
                )
                count++
            }
        }

        return count
    }

    /**
     * 주문 생성
     */
    private fun createOrders(userIds: List<Long>, productIds: List<Long>): List<Long> {
        val orderIds = mutableListOf<Long>()

        userIds.forEach { userId ->
            // 각 사용자당 1-3개 주문
            repeat(random.nextInt(1, 4)) {
                val itemCount = random.nextInt(1, 4)
                val items = mutableListOf<OrderItemData>()
                var subtotal = BigDecimal.ZERO

                repeat(itemCount) {
                    val productId = productIds.random()
                    val quantity = random.nextInt(1, 4)
                    val unitPrice = BigDecimal(random.nextInt(10000, 100000))

                    items.add(
                        OrderItemData(
                            productId = productId,
                            productName = "Product $productId",
                            unitPrice = unitPrice,
                            quantity = quantity
                        )
                    )
                    subtotal += unitPrice.multiply(BigDecimal(quantity))
                }

                val order = orderService.createOrder(
                    userId = userId,
                    items = items,
                    subtotal = subtotal,
                    tax = subtotal.multiply(BigDecimal("0.1"))
                )

                // 일부 주문은 상태 변경
                when (random.nextInt(5)) {
                    1 -> orderService.updateOrderStatus(order.id, OrderStatus.PAID)
                    2 -> orderService.updateOrderStatus(order.id, OrderStatus.COMPLETED)
                    3 -> orderService.updateOrderStatus(order.id, OrderStatus.CANCELLED)
                    else -> {} // PENDING 유지
                }

                orderIds.add(order.id)
            }
        }

        return orderIds
    }

    /**
     * 게시글 생성
     */
    private fun createPosts(userIds: List<Long>): List<Long> {
        val postIds = mutableListOf<Long>()
        val categories = listOf("공지사항", "자유게시판", "질문답변", "팁&노하우", "작품소개")

        repeat(20) {
            val post = postService.createPost(
                authorId = userIds.random(),
                title = faker.lorem().sentence(),
                content = faker.lorem().paragraphs(5).joinToString("\n\n"),
                category = categories.random(),
                imageUrl = null // 이미지 URL은 선택사항
            )

            // 일부 게시글은 조회수와 좋아요 증가
            repeat(random.nextInt(0, 100)) {
                postService.incrementViews(post.id)
            }
            repeat(random.nextInt(0, 50)) {
                postService.incrementLikes(post.id)
            }

            postIds.add(post.id)
        }

        return postIds
    }

    /**
     * 댓글 생성
     */
    private fun createComments(userIds: List<Long>, postIds: List<Long>): Int {
        var count = 0

        postIds.forEach { postId ->
            // 각 게시글당 평균 3개 댓글
            val commentCount = random.nextInt(0, 7)

            repeat(commentCount) {
                val comment = commentService.createComment(
                    postId = postId,
                    authorId = userIds.random(),
                    content = faker.lorem().sentence(),
                    parentId = null // 최상위 댓글
                )

                // 일부 댓글에 대댓글 추가
                if (random.nextBoolean()) {
                    commentService.createComment(
                        postId = postId,
                        authorId = userIds.random(),
                        content = faker.lorem().sentence(),
                        parentId = comment.id // 대댓글
                    )
                    count++
                }

                count++
            }
        }

        return count
    }

    /**
     * 리뷰 생성
     */
    private fun createReviews(userIds: List<Long>, productIds: List<Long>): Int {
        var count = 0

        productIds.forEach { productId ->
            // 각 상품당 평균 2개 리뷰
            val reviewCount = random.nextInt(0, 5)

            repeat(reviewCount) {
                reviewService.createReview(
                    productId = productId,
                    userId = userIds.random(),
                    rating = random.nextInt(1, 6), // Int 타입
                    content = faker.lorem().paragraph()
                )

                count++
            }
        }

        return count
    }
}
