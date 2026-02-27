package main.kotlin.sales

import java.time.LocalDateTime

class OrderPricingService(
    private val taxes: List<Tax>,
    private val promotions: List<Promotion>
) {

    fun calculate(items: List<OrderItemDraft>): OrderPricingResult {

        val pricedItems: List<OrderItem> = items.map { item ->

            val subtotal = item.unitPrice * item.quantity

            val discount = promotions
                .filter { it.appliesTo(item) }
                .sumOf { it.calculateDiscount(item) }

            val tax = taxes
                .filter { it.appliesTo(item) }
                .sumOf { it.calculate(item, subtotal - discount) }

            OrderItem(
                productCode = item.productCode,
                productName = item.productName,
                category = item.category,
                unitPrice = item.unitPrice,
                quantity = item.quantity,
                subtotal = subtotal,
                discountAmount = discount,
                taxAmount = tax,
                total = subtotal - discount + tax,
                createdAt = LocalDateTime.now()
            )
        }

        val subtotal = pricedItems.sumOf { it.subtotal }
        val discountAmount = pricedItems.sumOf { it.discountAmount }
        val taxAmount = pricedItems.sumOf { it.taxAmount }
        val total = subtotal - discountAmount + taxAmount

        return OrderPricingResult(
            items = pricedItems,
            subtotal = subtotal,
            discountAmount = discountAmount,
            taxAmount = taxAmount,
            total = total
        )
    }
}
