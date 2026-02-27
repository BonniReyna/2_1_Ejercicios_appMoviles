package main.kotlin.sales

interface OrderRepository {
    fun save(order: Order)
    fun findAll(): List<Order>
    fun findByCustomer(id: String): List<Order>
}