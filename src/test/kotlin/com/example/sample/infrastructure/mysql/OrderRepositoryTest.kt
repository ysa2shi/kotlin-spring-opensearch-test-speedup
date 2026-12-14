package com.example.sample.infrastructure.mysql

import com.example.sample.domain.Order
import com.example.sample.support.IntegrationTest
import com.example.sample.support.MySqlSeeder
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate

@IntegrationTest
@DisplayName("OrderRepository（MySQL）")
class OrderRepositoryTest(
    @Autowired private val orderRepository: OrderRepository,
    @Autowired private val seeder: MySqlSeeder,
) {
    @BeforeEach
    fun setUp() = seeder.reset()

    @Test
    @DisplayName("ユーザー名を付けて注文を返す")
    fun returnOrderWithUserName() {
        assertThat(orderRepository.findByUserId(2))
            .containsExactly(Order(103, "鈴木", "ダージリン ティー", 1500, LocalDate.of(2026, 5, 11)))
    }

    @Test
    @DisplayName("注文が複数あれば新しい順に返す")
    fun sortByOrderedOnDescending() {
        assertThat(orderRepository.findByUserId(1).map { it.id }).containsExactly(102, 101)
    }

    @Test
    @DisplayName("注文のないユーザーなら空を返す")
    fun returnEmptyWhenUserHasNoOrders() {
        assertThat(orderRepository.findByUserId(3)).isEmpty()
    }
}
