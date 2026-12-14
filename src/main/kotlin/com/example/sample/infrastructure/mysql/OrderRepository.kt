package com.example.sample.infrastructure.mysql

import com.example.sample.domain.Order
import org.apache.ibatis.annotations.Mapper

/** SQL は resources/mapper/OrderRepository.xml にある。 */
@Mapper
interface OrderRepository {
    /** ユーザーの注文履歴を新しい順に返す。 */
    fun findByUserId(userId: Long): List<Order>
}
