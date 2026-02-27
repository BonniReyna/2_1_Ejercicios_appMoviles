package main.kotlin.sales

class CategoryPromotion(
    private val applicableCategories: Set<String> = setOf("ELECTRONICS"),
    private val percentage: Double
) : Promotion {

    override fun appliesTo(item: OrderItemDraft): Boolean {
        return item.category in applicableCategories
    }

    override fun calculateDiscount(item: OrderItemDraft): Double {
        return item.unitPrice * item.quantity * percentage
    }
}