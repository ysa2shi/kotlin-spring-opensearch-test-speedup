package com.example.sample.api

import com.example.sample.support.IntegrationTest
import com.example.sample.support.MySqlSeeder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@IntegrationTest
@DisplayName("注文履歴API")
class OrderApiTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val seeder: MySqlSeeder,
) {
    @BeforeEach
    fun setUp() = seeder.reset()

    @Test
    @DisplayName("ユーザーの注文履歴を返す")
    fun returnOrdersOfUser() {
        mockMvc.get("/api/users/1/orders").andExpect {
            status { isOk() }
            content {
                json(
                    """
                    [
                      {"id": 102, "userName": "佐藤", "productName": "コーヒー ドリッパー", "amount": 2000, "orderedOn": "2026-05-10"},
                      {"id": 101, "userName": "佐藤", "productName": "エチオピア コーヒー", "amount": 1200, "orderedOn": "2026-04-01"}
                    ]
                    """,
                    JsonCompareMode.STRICT,
                )
            }
        }
    }

    @Test
    @DisplayName("注文のないユーザーなら空配列を返す")
    fun returnEmptyArrayWhenUserHasNoOrders() {
        mockMvc.get("/api/users/3/orders").andExpect {
            status { isOk() }
            content { json("[]", JsonCompareMode.STRICT) }
        }
    }
}
