package com.example.sample.support

import org.springframework.core.io.FileSystemResource
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator
import javax.sql.DataSource

/** MySQL はコミットした時点で読めるので、待つ必要がない。 */
class MySqlSeeder(private val dataSource: DataSource) {
    private val seed = ResourceDatabasePopulator(FileSystemResource("db/seed.sql")).apply {
        setSqlScriptEncoding("UTF-8")
    }

    fun reset() = seed.execute(dataSource)
}
