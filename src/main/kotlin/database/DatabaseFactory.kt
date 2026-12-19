
package database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.v1.jdbc.Database

object DatabaseFactory {

    val database: Database by lazy {
        val config = HikariConfig().apply {
            jdbcUrl = "jdbc:postgresql://localhost:5432/corporate_dev"
            driverClassName = "org.postgresql.Driver"

            username = System.getenv("DB_USER") ?: "comethru"
            password = System.getenv("DB_PASSWORD") ?: "      "

            maximumPoolSize = 10
            minimumIdle = 2
            isAutoCommit = false
        }

        val dataSource = HikariDataSource(config)
        Database.connect(dataSource)
    }
}
