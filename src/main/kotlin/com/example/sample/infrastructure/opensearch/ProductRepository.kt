package com.example.sample.infrastructure.opensearch

import com.example.sample.domain.Product
import org.opensearch.client.json.JsonData
import org.opensearch.client.opensearch.OpenSearchClient
import org.opensearch.client.opensearch._types.FieldSort
import org.opensearch.client.opensearch._types.FieldValue
import org.opensearch.client.opensearch._types.SortOptions
import org.opensearch.client.opensearch._types.SortOrder
import org.opensearch.client.opensearch._types.query_dsl.BoolQuery
import org.opensearch.client.opensearch._types.query_dsl.MatchQuery
import org.opensearch.client.opensearch._types.query_dsl.Query
import org.opensearch.client.opensearch._types.query_dsl.RangeQuery
import org.opensearch.client.opensearch.core.SearchRequest
import org.springframework.stereotype.Repository

@Repository
class ProductRepository(private val client: OpenSearchClient) {
    /** 商品名をキーワードで全文検索し、上限価格で絞り込んで安い順に返す。 */
    fun search(keyword: String, maxPrice: Int? = null): List<Product> {
        val conditions = BoolQuery.Builder().must(nameMatches(keyword))
        if (maxPrice != null) {
            conditions.filter(priceAtMost(maxPrice))
        }

        val request = SearchRequest.Builder()
            .index(INDEX)
            .query(conditions.build().toQuery())
            .sort(priceAscending())
            .build()

        return client.search(request, Product::class.java).hits().hits().mapNotNull { hit -> hit.source() }
    }

    private fun nameMatches(keyword: String): Query =
        MatchQuery.Builder().field("name").query(FieldValue.of(keyword)).build().toQuery()

    private fun priceAtMost(maxPrice: Int): Query =
        RangeQuery.Builder().field("price").lte(JsonData.of(maxPrice)).build().toQuery()

    private fun priceAscending(): SortOptions {
        val price = FieldSort.Builder().field("price").order(SortOrder.Asc).build()
        return SortOptions.Builder().field(price).build()
    }

    companion object {
        const val INDEX = "products"
    }
}
