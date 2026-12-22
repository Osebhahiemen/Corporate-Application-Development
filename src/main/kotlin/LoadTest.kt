
import database.DatabaseFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.delay
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun main() = runBlocking {
    val database = DatabaseFactory.database
    val pool = DatabaseFactory.hikariDataSource.hikariPoolMXBean

    println("Starting 100 concurrent database queries...")

    val startTime = System.currentTimeMillis()

    val jobs = (1..100).map { queryNumber ->
        async(Dispatchers.IO) {
            transaction(database) {
                exec("SELECT pg_sleep(0.1)")
            }
            println("Query $queryNumber completed")
        }
    }

    val monitor = async {
        while (jobs.any { !it.isCompleted }) {
            println(
                "Pool Status | Active: ${pool.activeConnections} | " +
                        "Idle: ${pool.idleConnections} | " +
                        "Waiting: ${pool.threadsAwaitingConnection} | " +
                        "Total: ${pool.totalConnections}"
            )
            delay(100)
        }
    }

    jobs.awaitAll()
    monitor.await()

    val duration = System.currentTimeMillis() - startTime

    println("--------------------------------")
    println("100 queries completed successfully.")
    println("Total execution time: ${duration} ms")
    println("Final active connections: ${pool.activeConnections}")
    println("Final idle connections: ${pool.idleConnections}")
    println("Final total connections: ${pool.totalConnections}")

    DatabaseFactory.hikariDataSource.close()
}
