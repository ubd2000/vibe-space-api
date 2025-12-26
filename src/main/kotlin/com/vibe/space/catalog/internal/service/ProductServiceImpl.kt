package com.vibe.space.catalog.internal.service

import com.vibe.space.catalog.api.ProductService
import com.vibe.space.catalog.api.dto.ProductResponse
import com.vibe.space.catalog.api.dto.toResponse
import com.vibe.space.catalog.api.events.ProductCreatedEvent
import com.vibe.space.catalog.api.events.ProductStockChangedEvent
import com.vibe.space.catalog.internal.domain.Product
import com.vibe.space.catalog.internal.repository.ProductRepository
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
@Transactional(readOnly = true)
internal class ProductServiceImpl(
    private val productRepository: ProductRepository,
    private val events: ApplicationEventPublisher
) : ProductService {

    override fun getAllProducts(): List<ProductResponse> {
        return productRepository.findAll().map { it.toResponse() }
    }

    override fun getActiveProducts(): List<ProductResponse> {
        return productRepository.findByActiveTrue().map { it.toResponse() }
    }

    override fun getProductById(id: Long): ProductResponse? {
        return productRepository.findById(id).orElse(null)?.toResponse()
    }

    @Transactional
    override fun createProduct(name: String, description: String?, price: BigDecimal, stock: Int): ProductResponse {
        val product = Product(
            name = name,
            description = description,
            price = price,
            stock = stock
        )
        val savedProduct = productRepository.save(product)

        // 이벤트 발행 - 다른 모듈에서 구독 가능
        events.publishEvent(
            ProductCreatedEvent(
                productId = savedProduct.id!!,
                productName = savedProduct.name
            )
        )

        return savedProduct.toResponse()
    }

    @Transactional
    override fun updateProductStock(id: Long, newStock: Int): ProductResponse? {
        val product = productRepository.findById(id).orElse(null) ?: return null
        val previousStock = product.stock
        product.stock = newStock

        val updatedProduct = productRepository.save(product)

        // 재고 변경 이벤트 발행
        events.publishEvent(
            ProductStockChangedEvent(
                productId = updatedProduct.id!!,
                previousStock = previousStock,
                newStock = newStock
            )
        )

        return updatedProduct.toResponse()
    }

    @Transactional
    override fun deactivateProduct(id: Long): Boolean {
        val product = productRepository.findById(id).orElse(null) ?: return false
        product.active = false
        productRepository.save(product)
        return true
    }

    @Transactional
    override fun updateSalesCount(productId: Long, quantity: Int): ProductResponse? {
        val product = productRepository.findById(productId).orElse(null) ?: return null

        // 판매량 증가
        product.sales += quantity

        // 재고 감소 (0 이하로 내려가지 않도록)
        product.stock = maxOf(0, product.stock - quantity)

        return productRepository.save(product).toResponse()
    }

    @Transactional
    override fun updateRating(productId: Long, newRating: Double, reviewCount: Int): ProductResponse? {
        val product = productRepository.findById(productId).orElse(null) ?: return null

        product.rating = newRating
        product.reviewCount = reviewCount

        return productRepository.save(product).toResponse()
    }
}
