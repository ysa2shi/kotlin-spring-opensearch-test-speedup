package com.example.sample.support

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import

/** 全テストで同じ構成にして、Spring のコンテキストとコンテナを使い回す。 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(OpenSearchTestConfig::class, MySqlTestConfig::class)
annotation class IntegrationTest
