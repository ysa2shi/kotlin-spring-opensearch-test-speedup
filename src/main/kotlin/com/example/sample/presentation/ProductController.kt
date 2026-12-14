package com.example.sample.presentation

import com.example.sample.domain.Product
import com.example.sample.infrastructure.opensearch.ProductRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class ProductController(private val productRepository: ProductRepository) {
    @GetMapping("/api/products")
    fun search(
        @RequestParam keyword: String,
        @RequestParam(required = false) maxPrice: Int?,
    ): List<Product> = productRepository.search(keyword, maxPrice)
}
