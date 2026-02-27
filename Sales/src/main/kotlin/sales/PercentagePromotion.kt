package main.kotlin.sales

class PercentagePromotion(
    private val percentage: Double
) : Promotion {

    override fun appliesTo(item: OrderItemDraft): Boolean = true
    override fun calculateDiscount(item: OrderItemDraft): Double {
        return item.unitPrice * item.quantity * percentage
    }

}