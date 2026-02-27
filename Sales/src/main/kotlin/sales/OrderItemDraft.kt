package main.kotlin.sales

data class OrderItemDraft(
    val productCode: String,
    val productName: String,
    val category: String,
    val unitPrice: Double,
    val quantity: Int,
    val taxable: Boolean
) {
    init {
        require(quantity > 0) { "Quantity must be greater than zero" }
        require(unitPrice >= 0) { "Unit price must be positive" }
    }
}