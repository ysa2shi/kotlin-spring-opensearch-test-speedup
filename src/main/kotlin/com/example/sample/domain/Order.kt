package com.example.sample.domain

import java.time.LocalDate

data class Order(
    val id: Long,
    val userName: String,
    val productName: String,
    val amount: Int,
    val orderedOn: LocalDate,
)
