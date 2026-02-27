package main.kotlin.sales

class Car {

    private val items = mutableListOf<OrderItemDraft>()

    fun addItem(orderItemDraft: OrderItemDraft) {
        items.add(orderItemDraft)
    }

    fun removeItem(orderItemDraft: OrderItemDraft, quantity: Int) {
        require(quantity > 0) { "Quantity must be greater than zero" }

        val index = items.indexOfFirst { it.productCode == orderItemDraft.productCode }
        require(index >= 0) { "Item not found in cart" }

        val current = items[index]
        val newQuantity = current.quantity - quantity

        if (newQuantity > 0) {
            items[index] = current.copy(quantity = newQuantity)
        } else {
            items.removeAt(index)
        }
    }

    fun getItems(): List<OrderItemDraft> = items.toList()

    fun isEmpty(): Boolean = items.isEmpty()

    fun clear() {
        items.clear()
    }
}