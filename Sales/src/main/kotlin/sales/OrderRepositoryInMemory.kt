package main.kotlin.sales


class OrderRepositoryInMemory : OrderRepository {

    private val orders = mutableListOf<Order>()

    override fun save(order: Order) {
        orders.add(order)
    }

    override fun findAll(): List<Order> =
        orders.toList()

    override fun findByCustomer(id: String): List<Order> =
        orders.filter { it.customer.id == id }
}
