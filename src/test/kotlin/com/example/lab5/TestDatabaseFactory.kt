
package com.example.lab5

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.github.cdimascio.dotenv.dotenv
import models.Clients
import models.Products
import models.Lab5Orders
import models.Lab5OrderItems
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

object TestDatabaseFactory {

    private val env = dotenv {
        directory = "."
        filename = ".env"
        ignoreIfMissing = false
    }

    private val dataSource: HikariDataSource by lazy {
        val config = HikariConfig().apply {

            jdbcUrl = System.getenv("DB_TEST_URL")
                ?.takeIf { it.isNotBlank() }
                ?: env["DB_TEST_URL"]?.takeIf { it.isNotBlank() }
                        ?: error("DB_TEST_URL is missing")

            username = System.getenv("DB_USER")
                ?.takeIf { it.isNotBlank() }
                ?: env["DB_USER"]?.takeIf { it.isNotBlank() }
                        ?: error("DB_USER is missing")

            password = System.getenv("DB_PASSWORD")
                ?.takeIf { it.isNotBlank() }
                ?: env["DB_PASSWORD"]?.takeIf { it.isNotBlank() }
                        ?: error("DB_PASSWORD is missing")

            // Prevent tests from using the development database.
            require(jdbcUrl.contains("/corporate_test")) {
                "Integration tests must use the corporate_test database."
            }

            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = 5
            minimumIdle = 1
            isAutoCommit = false
            poolName = "CorporateTestPool"
        }

        HikariDataSource(config)
    }

    val database: Database by lazy {
        Database.connect(dataSource)
    }

    fun createSchema() {
        transaction(database) {
            SchemaUtils.create(
                Clients,
                Products,
                Lab5Orders,
                Lab5OrderItems
            )
        }
    }

    fun close() {
        dataSource.close()
    }
}
