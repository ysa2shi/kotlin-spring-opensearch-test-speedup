package com.example.sample.support

import com.example.sample.domain.Product
import com.example.sample.infrastructure.opensearch.ProductRepository.Companion.INDEX
import org.opensearch.client.opensearch.OpenSearchClient
import org.opensearch.client.opensearch.core.BulkRequest
import org.opensearch.client.opensearch.core.bulk.BulkOperation
import org.opensearch.client.opensearch.core.bulk.IndexOperation
import org.opensearch.client.opensearch.generic.OpenSearchGenericClient.ClientOptions
import org.opensearch.client.opensearch.generic.Requests
import org.opensearch.client.opensearch.indices.DeleteIndexRequest
import java.io.File

/** OpenSearch に書き込んだドキュメントは、refresh されるまで検索にヒットしない。 */
class OpenSearchSeeder(private val client: OpenSearchClient) {
    private val indexDefinition = File("opensearch/index.json").readText()

    fun reset() {
        recreateIndex()
        insertProducts()
    }

    /** 本番と同じ定義 (refresh_interval は3秒) でインデックスを作り直す。 */
    private fun recreateIndex() {
        client.indices().delete(DeleteIndexRequest.Builder().index(INDEX).ignoreUnavailable(true).build())

        val request = Requests.builder().method("PUT").endpoint(INDEX).json(indexDefinition).build()
        client.generic().withClientOptions(ClientOptions.throwOnHttpErrors()).execute(request).close()
    }

    private fun insertProducts() {
        val request = BulkRequest.Builder()
            .operations(testProducts.map { product -> indexOperation(product) })
            .refresh(SeedRefresh.current.refresh)
            .build()

        val response = client.bulk(request)
        check(!response.errors()) { "事前データの投入に失敗: ${response.items().mapNotNull { item -> item.error() }}" }
    }

    private fun indexOperation(product: Product): BulkOperation {
        val operation = IndexOperation.Builder<Product>()
            .index(INDEX)
            .id(product.id.toString())
            .document(product)
            .build()
        return BulkOperation.Builder().index(operation).build()
    }
}
