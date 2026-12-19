
package models

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object Clients : IntIdTable("clients") {
    val name = varchar("name", 100)
    val email = varchar("email", 150).uniqueIndex()
    val company = varchar("company", 100)
}

object Products : IntIdTable("products") {
    val name = varchar("name", 100)
    val price = decimal("price", 12, 2)
    val stock = integer("stock")
}

object Orders : IntIdTable("orders") {
    val client = reference("client_id", Clients)
    val orderDate = long("order_date")
    val status = varchar("status", 30).default("PENDING")
}

object OrderItems : IntIdTable("order_items") {
    val order = reference("order_id", Orders)
    val product = reference("product_id", Products)
    val quantity = integer("quantity")
    val unitPrice = decimal("unit_price", 12, 2)
}
