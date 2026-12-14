package com.example.sample.infrastructure.opensearch

import com.example.sample.domain.Product
import com.example.sample.support.IntegrationTest
import com.example.sample.support.OpenSearchSeeder
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

@IntegrationTest
@DisplayName("ProductRepository（OpenSearch）")
class ProductRepositoryTest(
    @Autowired private val productRepository: ProductRepository,
    @Autowired private val seeder: OpenSearchSeeder,
) {
    @BeforeEach
    fun setUp() = seeder.reset()

    @Test
    @DisplayName("キーワードに一致する商品を返す")
    fun searchByKeyword() {
        assertThat(productRepository.search("ダージリン"))
            .containsExactly(Product(3, "ダージリン ティー", 1500))
    }

    @Test
    @DisplayName("一致する商品が複数あれば安い順に返す")
    fun sortByPriceAscending() {
        assertThat(productRepository.search("コーヒー").map { it.id }).containsExactly(2, 1, 4)
    }

    @Test
    @DisplayName("上限価格と同額の商品までに絞り込む")
    fun filterByMaxPriceInclusive() {
        assertThat(productRepository.search("コーヒー", maxPrice = 1200).map { it.id }).containsExactly(2, 1)
    }

    @Test
    @DisplayName("一致する商品がなければ空を返す")
    fun returnEmptyWhenNoProductMatches() {
        assertThat(productRepository.search("存在しない商品")).isEmpty()
    }
}
