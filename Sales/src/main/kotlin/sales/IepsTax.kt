package main.kotlin.sales

class IepsTax(
    private val rate: Double = 0.08,
    private val applicableCategories: Set<String> = setOf("ALCOHOL", "TOBACCO")
) : Tax {

    override fun appliesTo(item: OrderItemDraft): Boolean {
        return item.category in applicableCategories
    }

    override fun calculate(
        item: OrderItemDraft,
        baseAmount: Double
    ): Double {
        return baseAmount * rate
    }
}