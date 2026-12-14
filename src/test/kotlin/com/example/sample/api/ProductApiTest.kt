package com.example.sample.api

import com.example.sample.support.IntegrationTest
import com.example.sample.support.OpenSearchSeeder
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@IntegrationTest
@DisplayName("商品検索API")
class ProductApiTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val seeder: OpenSearchSeeder,
) {
    @BeforeEach
    fun setUp() = seeder.reset()

    @Test
    @DisplayName("キーワードと上限価格で商品を検索する")
    fun searchByKeywordAndMaxPrice() {
        mockMvc.get("/api/products?keyword={keyword}&maxPrice={maxPrice}", "コーヒー", 1200).andExpect {
            status { isOk() }
            content {
                json(
                    """
                    [
                      {"id": 2, "name": "ブラジル コーヒー", "price": 900},
                      {"id": 1, "name": "エチオピア コーヒー", "price": 1200}
                    ]
                    """,
                    JsonCompareMode.STRICT,
                )
            }
        }
    }

    @Test
    @DisplayName("一致する商品がなければ空配列を返す")
    fun returnEmptyArrayWhenNoProductMatches() {
        mockMvc.get("/api/products?keyword={keyword}", "存在しない商品").andExpect {
            status { isOk() }
            content { json("[]", JsonCompareMode.STRICT) }
        }
    }

    @Test
    @DisplayName("キーワードがなければ400を返す")
    fun returnBadRequestWithoutKeyword() {
        mockMvc.get("/api/products").andExpect { status { isBadRequest() } }
    }
}
