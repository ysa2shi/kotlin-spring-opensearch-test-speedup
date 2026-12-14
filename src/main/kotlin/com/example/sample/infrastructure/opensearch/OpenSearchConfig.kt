package com.example.sample.infrastructure.opensearch

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.apache.hc.core5.http.HttpHost
import org.opensearch.client.json.jackson.JacksonJsonpMapper
import org.opensearch.client.opensearch.OpenSearchClient
import org.opensearch.client.transport.OpenSearchTransport
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@ConfigurationProperties("opensearch")
data class OpenSearchProperties(val url: String)

@Configuration
class OpenSearchConfig {
    @Bean
    fun openSearchTransport(properties: OpenSearchProperties): OpenSearchTransport =
        ApacheHttpClient5TransportBuilder
            .builder(HttpHost.create(properties.url))
            .setMapper(JacksonJsonpMapper(jacksonObjectMapper()))
            .build()

    @Bean
    fun openSearchClient(transport: OpenSearchTransport) = OpenSearchClient(transport)
}
