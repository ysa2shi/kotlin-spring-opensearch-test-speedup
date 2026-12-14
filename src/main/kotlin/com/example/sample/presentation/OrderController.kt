package com.example.sample.presentation

import com.example.sample.domain.Order
import com.example.sample.infrastructure.mysql.OrderRepository
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class OrderController(private val orderRepository: OrderRepository) {
    @GetMapping("/api/users/{userId}/orders")
    fun findByUser(@PathVariable userId: Long): List<Order> = orderRepository.findByUserId(userId)
}
