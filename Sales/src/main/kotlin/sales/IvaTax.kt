package main.kotlin.sales

class IvaTax (val rate: Double=0.16) : Tax {
    override fun appliesTo(item: OrderItemDraft): Boolean =
        item.taxable

    override fun calculate(item: OrderItemDraft, baseAmount: Double): Double =
        baseAmount *  rate
}

