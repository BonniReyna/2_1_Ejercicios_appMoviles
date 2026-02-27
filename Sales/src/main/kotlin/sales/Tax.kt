package main.kotlin.sales

interface Tax {
    fun appliesTo(item: OrderItemDraft): Boolean
    fun calculate(item: OrderItemDraft,  baseAmount: Double): Double
}