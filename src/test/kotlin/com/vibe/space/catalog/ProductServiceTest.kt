package com.vibe.space.catalog

import com.vibe.space.catalog.api.ProductService
import com.vibe.space.catalog.internal.repository.ProductRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProductServiceTest {

    @Autowired
    private lateinit var productService: ProductService

    @Autowired
    private lateinit var productRepository: ProductRepository

    @BeforeEach
    fun setUp() {
        productRepository.deleteAll()
    }

    @Test
    fun `제품을 생성할 수 있다`() {
        // given
        val name = "Test Product"
        val description = "Test Description"
        val price = BigDecimal("29.99")
        val stock = 100

        // when
        val product = productService.createProduct(
            name = name,
            description = description,
            price = price,
            stock = stock
        )

        // then
        assertThat(product.id).isNotNull
        assertThat(product.name).isEqualTo(name)
        assertThat(product.description).isEqualTo(description)
        assertThat(product.price).isEqualTo(price)
        assertThat(product.stock).isEqualTo(stock)
        assertThat(product.active).isTrue
    }

    @Test
    fun `ID로 제품을 조회할 수 있다`() {
        // given
        val product = productService.createProduct(
            name = "Find Product",
            description = "Description",
            price = BigDecimal("19.99"),
            stock = 50
        )

        // when
        val foundProduct = productService.getProductById(product.id!!)

        // then
        assertThat(foundProduct).isNotNull
        assertThat(foundProduct?.name).isEqualTo("Find Product")
    }

    @Test
    fun `제품 재고를 업데이트할 수 있다`() {
        // given
        val product = productService.createProduct(
            name = "Stock Product",
            description = "Description",
            price = BigDecimal("39.99"),
            stock = 100
        )
        val newStock = 75

        // when
        val updatedProduct = productService.updateProductStock(product.id!!, newStock)

        // then
        assertThat(updatedProduct).isNotNull
        assertThat(updatedProduct?.stock).isEqualTo(newStock)
    }

    @Test
    fun `제품을 비활성화할 수 있다`() {
        // given
        val product = productService.createProduct(
            name = "Deactivate Product",
            description = "Description",
            price = BigDecimal("49.99"),
            stock = 20
        )

        // when
        val result = productService.deactivateProduct(product.id!!)

        // then
        assertThat(result).isTrue
        val deactivatedProduct = productService.getProductById(product.id!!)
        assertThat(deactivatedProduct?.active).isFalse
    }

    @Test
    fun `활성 제품만 조회할 수 있다`() {
        // given
        val activeProduct = productService.createProduct(
            name = "Active Product",
            description = "Description",
            price = BigDecimal("59.99"),
            stock = 30
        )
        val inactiveProduct = productService.createProduct(
            name = "Inactive Product",
            description = "Description",
            price = BigDecimal("69.99"),
            stock = 40
        )
        productService.deactivateProduct(inactiveProduct.id!!)

        // when
        val activeProducts = productService.getActiveProducts()

        // then
        assertThat(activeProducts).hasSize(1)
        assertThat(activeProducts[0].id).isEqualTo(activeProduct.id)
    }

    @Test
    fun `모든 제품을 조회할 수 있다`() {
        // given
        productService.createProduct("Product 1", "Desc 1", BigDecimal("10.00"), 10)
        productService.createProduct("Product 2", "Desc 2", BigDecimal("20.00"), 20)
        productService.createProduct("Product 3", "Desc 3", BigDecimal("30.00"), 30)

        // when
        val allProducts = productService.getAllProducts()

        // then
        assertThat(allProducts).hasSize(3)
    }
}
