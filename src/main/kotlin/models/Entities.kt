
package models

import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

class Client(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Client>(Clients)

    var name by Clients.name
    var email by Clients.email
    var company by Clients.company

    val orders by Order referrersOn Orders.client
}

class Product(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Product>(Products)

    var name by Products.name
    var price by Products.price
    var stock by Products.stock

    val orderItems by OrderItem referrersOn OrderItems.product
}

class Order(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Order>(Orders)

    var client by Client referencedOn Orders.client
    var orderDate by Orders.orderDate
    var status by Orders.status

    val items by OrderItem referrersOn OrderItems.order
}

class OrderItem(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<OrderItem>(OrderItems)

    var order by Order referencedOn OrderItems.order
    var product by Product referencedOn OrderItems.product
    var quantity by OrderItems.quantity
    var unitPrice by OrderItems.unitPrice
}
