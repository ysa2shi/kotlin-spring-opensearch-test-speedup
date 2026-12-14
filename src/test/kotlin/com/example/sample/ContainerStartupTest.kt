package com.example.sample

import com.example.sample.support.IntegrationTest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test

/** コンテナと Spring の起動時間をここで計上し、以降のテストの秒数と分ける。 */
@IntegrationTest
@DisplayName("コンテナの起動")
@Order(1)
class ContainerStartupTest {
    @Test
    @DisplayName("コンテナとアプリケーションが起動する")
    fun startContainers() = Unit
}
