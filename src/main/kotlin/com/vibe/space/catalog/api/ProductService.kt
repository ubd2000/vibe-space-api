package com.vibe.space.catalog.api

import com.vibe.space.catalog.api.dto.ProductResponse
import java.math.BigDecimal

interface ProductService {

    fun getAllProducts(): List<ProductResponse>

    fun getActiveProducts(): List<ProductResponse>

    fun getProductById(id: Long): ProductResponse?

    fun createProduct(name: String, description: String?, price: BigDecimal, stock: Int): ProductResponse

    fun updateProductStock(id: Long, newStock: Int): ProductResponse?

    fun deactivateProduct(id: Long): Boolean

    /**
     * 제품 판매량 업데이트 (주문 완료 시 호출)
     * 판매량을 증가시키고 재고를 감소시킵니다.
     */
    fun updateSalesCount(productId: Long, quantity: Int): ProductResponse?

    /**
     * 제품 평점 업데이트 (리뷰 생성/삭제 시 호출)
     */
    fun updateRating(productId: Long, newRating: Double, reviewCount: Int): ProductResponse?
}
