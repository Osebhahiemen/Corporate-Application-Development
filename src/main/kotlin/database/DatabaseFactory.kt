package database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.github.cdimascio.dotenv.dotenv
import org.jetbrains.exposed.v1.jdbc.Database

object DatabaseFactory {

    private val env = dotenv {
        directory = "."
        filename = ".env"
        ignoreIfMissing = true
    }

    private val dataSource: HikariDataSource by lazy {
        val config = HikariConfig().apply {
            connectionTimeout = 30_000
            idleTimeout = 600_000
            maxLifetime = 1_800_000

            jdbcUrl = System.getenv("DB_URL")
                ?.takeIf { it.isNotBlank() }
                ?: env["DB_URL"]?.takeIf { it.isNotBlank() }
                        ?: error("DB_URL is missing")

            username = System.getenv("DB_USER")
                ?.takeIf { it.isNotBlank() }
                ?: env["DB_USER"]?.takeIf { it.isNotBlank() }
                        ?: error("DB_USER is missing")

            password = System.getenv("DB_PASSWORD")
                ?.takeIf { it.isNotBlank() }
                ?: env["DB_PASSWORD"]?.takeIf { it.isNotBlank() }
                        ?: error("DB_PASSWORD is missing")

            driverClassName = "org.postgresql.Driver"

            maximumPoolSize = 10
            minimumIdle = 2
            isAutoCommit = false

            poolName = "CorporateAppPool"
        }

        HikariDataSource(config)
    }

    val database: Database by lazy {
        Database.connect(dataSource)
    }
    val hikariDataSource: HikariDataSource
        get() = dataSource

}