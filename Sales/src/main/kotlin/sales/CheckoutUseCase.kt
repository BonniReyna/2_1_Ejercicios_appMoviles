package main.kotlin.sales

class CheckoutUseCase(
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
    private val pricingService: OrderPricingService
) {

    fun checkout(customer: Customer, items: List<OrderItemDraft>) {

        // 1️⃣ Validar stock
        items.forEach { item ->
            val product = productRepository.findByCode(item.productCode)
                ?: error("Product not found: ${item.productCode}")

            check(product.stock >= item.quantity) {
                "Insufficient stock for ${product.code}"
            }
        }

        // 2️⃣ Reducir stock
        items.forEach { item ->
            reduceStock(item.productCode, item.quantity)
        }

        // 3️⃣ Calcular precios
        val pricingResult = pricingService.calculate(items)

        // 4️⃣ Crear y guardar orden
        val order = Order.from(customer, pricingResult)
        orderRepository.save(order)
    }

    fun reduceStock(productCode: String, quantity: Int) {
        val product = productRepository.findByCode(productCode)
            ?: error("Product not found: $productCode")

        val productUpdated = product.copy(
            stock = product.stock - quantity
        )

        productRepository.update(productUpdated)
    }
}