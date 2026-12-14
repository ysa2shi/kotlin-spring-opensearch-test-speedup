package com.example.sample.support

import org.opensearch.client.opensearch.OpenSearchClient
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.test.context.DynamicPropertyRegistrar
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.wait.strategy.Wait
import java.time.Duration

@TestConfiguration(proxyBeanMethods = false)
class OpenSearchTestConfig {
    @Bean
    fun openSearchContainer(): GenericContainer<*> =
        GenericContainer("opensearchproject/opensearch:3.7.0")
            .withExposedPorts(9200)
            .withEnv("discovery.type", "single-node")
            .withEnv("DISABLE_SECURITY_PLUGIN", "true")
            .withEnv("DISABLE_INSTALL_DEMO_CONFIG", "true")
            .withEnv("OPENSEARCH_JAVA_OPTS", "-Xms512m -Xmx512m")
            .withEnv("cluster.routing.allocation.disk.threshold_enabled", "false")
            .waitingFor(
                Wait.forHttp("/_cluster/health?wait_for_status=yellow")
                    .forPort(9200)
                    .withStartupTimeout(Duration.ofMinutes(3)),
            )

    @Bean
    fun openSearchUrl(openSearchContainer: GenericContainer<*>) = DynamicPropertyRegistrar { registry ->
        registry.add("opensearch.url") {
            "http://${openSearchContainer.host}:${openSearchContainer.getMappedPort(9200)}"
        }
    }

    @Bean
    fun openSearchSeeder(client: OpenSearchClient) = OpenSearchSeeder(client)
}
