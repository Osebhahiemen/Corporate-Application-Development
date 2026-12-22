
package models

import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable

object Lab5Orders : UUIDTable("lab5_orders") {
    val client = reference("client_id", Clients)
    val orderDate = long("order_date")
    val status = varchar("status", 30).default("PENDING")
    val version = integer("version").default(0)
}

object Lab5OrderItems : UUIDTable("lab5_order_items") {
    val order = reference("order_id", Lab5Orders)
    val product = reference("product_id", Products)
    val quantity = integer("quantity")
    val unitPrice = decimal("unit_price", 12, 2)
}
