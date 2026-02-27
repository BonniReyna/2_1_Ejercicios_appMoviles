package main.kotlin.sales

interface Promotion {

    fun appliesTo(item: OrderItemDraft): Boolean

    /**
     * Retorna el MONTO de descuento,
     * no el porcentaje
     */
    fun calculateDiscount(item: OrderItemDraft): Double
}
