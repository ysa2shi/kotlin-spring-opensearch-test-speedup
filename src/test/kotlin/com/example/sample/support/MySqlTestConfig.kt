package com.example.sample.support

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.mysql.MySQLContainer
import org.testcontainers.utility.MountableFile
import javax.sql.DataSource

@TestConfiguration(proxyBeanMethods = false)
class MySqlTestConfig {
    @Bean
    @ServiceConnection
    fun mySqlContainer(): MySQLContainer =
        MySQLContainer("mysql:8.4")
            .withCopyFileToContainer(
                MountableFile.forHostPath("db/schema.sql"),
                "/docker-entrypoint-initdb.d/schema.sql",
            )

    @Bean
    fun mySqlSeeder(dataSource: DataSource) = MySqlSeeder(dataSource)
}
