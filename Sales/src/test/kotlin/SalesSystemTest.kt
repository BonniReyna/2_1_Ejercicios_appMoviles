package test.kotlin

import main.kotlin.sales.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.assertThrows

class SalesSystemTest {

    private lateinit var productRepository: ProductRepository
    private lateinit var orderRepository: OrderRepository
    private lateinit var pricingService: OrderPricingService
    private lateinit var checkoutUseCase: CheckoutUseCase
    private lateinit var car: Car

    @BeforeEach
    fun setup() {
        // Inicializar repositorios y servicios
        productRepository = ProductRepositoryInMemory()
        orderRepository = OrderRepositoryInMemory()

        // Configurar impuestos: IVA (16%) y IEPS (8% para alcohol y tabaco)
        val taxes = listOf(
            IvaTax(rate = 0.16),
            IepsTax(rate = 0.08, applicableCategories = setOf("ALCOHOL", "TOBACCO"))
        )

        // Configurar promociones
        val promotions = listOf(
            CategoryPromotion(applicableCategories = setOf("ELECTRONICS"), percentage = 0.10),
            PercentagePromotion(percentage = 0.05)
        )

        pricingService = OrderPricingService(taxes, promotions)
        checkoutUseCase = CheckoutUseCase(productRepository, orderRepository, pricingService)
        car = Car()

        // Cargar productos de prueba
        loadTestProducts()
    }

    private fun loadTestProducts() {
        productRepository.save(
            Product(
                code = "LAPTOP001",
                description = "Laptop Dell XPS",
                category = "ELECTRONICS",
                price = 1000.0,
                stock = 10,
                taxable = true
            )
        )

        productRepository.save(
            Product(
                code = "PHONE001",
                description = "iPhone 15",
                category = "ELECTRONICS",
                price = 800.0,
                stock = 5,
                taxable = true
            )
        )

        productRepository.save(
            Product(
                code = "WINE001",
                description = "Red Wine Premium",
                category = "ALCOHOL",
                price = 50.0,
                stock = 20,
                taxable = true
            )
        )

        productRepository.save(
            Product(
                code = "BOOK001",
                description = "Kotlin Programming",
                category = "BOOKS",
                price = 30.0,
                stock = 15,
                taxable = false
            )
        )

        productRepository.save(
            Product(
                code = "CIGAR001",
                description = "Premium Cigars",
                category = "TOBACCO",
                price = 100.0,
                stock = 8,
                taxable = true
            )
        )
    }

    // ============================================
    // TESTS DE PRODUCTO
    // ============================================

    @Test
    @DisplayName("Producto debe tener código, descripción, categoría, precio, stock y aplicación de impuesto")
    fun testProductStructure() {
        val product = productRepository.findByCode("LAPTOP001")

        assertNotNull(product)
        assertEquals("LAPTOP001", product?.code)
        assertEquals("Laptop Dell XPS", product?.description)
        assertEquals("ELECTRONICS", product?.category)
        assertEquals(1000.0, product?.price)
        assertEquals(10, product?.stock)
        assertTrue(product?.taxable ?: false)
    }

    @Test
    @DisplayName("Producto puede no aplicar impuesto")
    fun testProductWithoutTax() {
        val product = productRepository.findByCode("BOOK001")

        assertNotNull(product)
        assertFalse(product?.taxable ?: true)
    }

    // ============================================
    // TESTS DE CLIENTE
    // ============================================

    @Test
    @DisplayName("Cliente debe tener id, nombre, correo e historial de compras")
    fun testCustomerStructure() {
        val customer = Customer(
            id = "CUST001",
            name = "Juan Pérez",
            email = "juan@example.com"
        )

        assertEquals("CUST001", customer.id)
        assertEquals("Juan Pérez", customer.name)
        assertEquals("juan@example.com", customer.email)
        assertTrue(customer.getPurchaseHistory().isEmpty())
    }

    @Test
    @DisplayName("Cliente puede tener historial de compras")
    fun testCustomerPurchaseHistory() {
        val customer = Customer(
            id = "CUST001",
            name = "Juan Pérez",
            email = "juan@example.com"
        )

        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)
        )

        val pricingResult = pricingService.calculate(items)
        val order = Order.from(customer, pricingResult)

        customer.addOrder(order)

        assertEquals(1, customer.getPurchaseHistory().size)
        assertEquals(order.id, customer.getPurchaseHistory()[0].id)
    }

    // ============================================
    // TESTS DE CARRITO (Car)
    // ============================================

    @Test
    @DisplayName("Carrito debe permitir agregar productos temporalmente")
    fun testCarAddItem() {
        val item = OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 2, true)

        car.addItem(item)

        assertEquals(1, car.getItems().size)
        assertEquals("LAPTOP001", car.getItems()[0].productCode)
        assertEquals(2, car.getItems()[0].quantity)
    }

    @Test
    @DisplayName("Carrito debe permitir agregar múltiples productos")
    fun testCarAddMultipleItems() {
        val item1 = OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)
        val item2 = OrderItemDraft("PHONE001", "iPhone 15", "ELECTRONICS", 800.0, 2, true)

        car.addItem(item1)
        car.addItem(item2)

        assertEquals(2, car.getItems().size)
        assertFalse(car.isEmpty())
    }

    @Test
    @DisplayName("Carrito debe permitir remover productos")
    fun testCarRemoveItem() {
        val item = OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 3, true)

        car.addItem(item)
        car.removeItem(item, 1)

        assertEquals(1, car.getItems().size)
        assertEquals(2, car.getItems()[0].quantity)
    }

    @Test
    @DisplayName("Carrito debe eliminar producto completamente si la cantidad es cero")
    fun testCarRemoveItemCompletely() {
        val item = OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 2, true)

        car.addItem(item)
        car.removeItem(item, 2)

        assertTrue(car.isEmpty())
    }

    @Test
    @DisplayName("Carrito debe lanzar error al remover producto inexistente")
    fun testCarRemoveNonExistentItem() {
        val item = OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)

        assertThrows<IllegalArgumentException> {
            car.removeItem(item, 1)
        }
    }

    @Test
    @DisplayName("Carrito debe permitir limpiar todos los productos")
    fun testCarClear() {
        val item1 = OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)
        val item2 = OrderItemDraft("PHONE001", "iPhone 15", "ELECTRONICS", 800.0, 1, true)

        car.addItem(item1)
        car.addItem(item2)
        car.clear()

        assertTrue(car.isEmpty())
    }

    // ============================================
    // TESTS DE VERIFICACIÓN DE STOCK
    // ============================================

    @Test
    @DisplayName("Debe verificar stock antes de confirmar orden")
    fun testStockVerificationBeforeCheckout() {
        val customer = Customer("CUST001", "Juan Pérez", "juan@example.com")
        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 2, true)
        )

        // Stock inicial es 10, pedimos 2
        assertDoesNotThrow {
            checkoutUseCase.checkout(customer, items)
        }

        // Verificar que el stock se redujo
        val product = productRepository.findByCode("LAPTOP001")
        assertEquals(8, product?.stock)
    }

    @Test
    @DisplayName("Debe rechazar orden si no hay stock suficiente")
    fun testInsufficientStockRejection() {
        val customer = Customer("CUST001", "Juan Pérez", "juan@example.com")
        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 15, true)
        )

        // Stock inicial es 10, pedimos 15
        val exception = assertThrows<IllegalStateException> {
            checkoutUseCase.checkout(customer, items)
        }

        assertTrue(exception.message?.contains("Insufficient stock") ?: false)
    }

    @Test
    @DisplayName("Stock debe reducirse correctamente después de checkout")
    fun testStockReduction() {
        val customer = Customer("CUST001", "Juan Pérez", "juan@example.com")
        val initialStock = productRepository.findByCode("PHONE001")?.stock ?: 0

        val items = listOf(
            OrderItemDraft("PHONE001", "iPhone 15", "ELECTRONICS", 800.0, 3, true)
        )

        checkoutUseCase.checkout(customer, items)

        val finalStock = productRepository.findByCode("PHONE001")?.stock ?: 0
        assertEquals(initialStock - 3, finalStock)
    }

    // ============================================
    // TESTS DE IMPUESTOS
    // ============================================

    @Test
    @DisplayName("Debe calcular IVA correctamente (16%)")
    fun testIvaTaxCalculation() {
        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)
        )

        val result = pricingService.calculate(items)

        // Subtotal = 1000
        // Descuento (5% general + 10% electrónicos) = 150
        // Base imponible = 1000 - 150 = 850
        // IVA 16% sobre 850 = 136
        assertEquals(1000.0, result.subtotal, 0.01)
        assertEquals(136.0, result.taxAmount, 0.01)
    }

    @Test
    @DisplayName("Debe calcular IEPS correctamente para ALCOHOL (8%)")
    fun testIepsTaxForAlcohol() {
        val items = listOf(
            OrderItemDraft("WINE001", "Red Wine Premium", "ALCOHOL", 50.0, 2, true)
        )

        val result = pricingService.calculate(items)

        // Subtotal = 100
        // Descuento 5% = 5
        // Base imponible = 95
        // IVA 16% = 15.2
        // IEPS 8% = 7.6
        // Total impuestos = 22.8
        assertEquals(100.0, result.subtotal, 0.01)
        assertEquals(22.8, result.taxAmount, 0.01)
    }

    @Test
    @DisplayName("Debe calcular IEPS correctamente para TOBACCO (8%)")
    fun testIepsTaxForTobacco() {
        val items = listOf(
            OrderItemDraft("CIGAR001", "Premium Cigars", "TOBACCO", 100.0, 1, true)
        )

        val result = pricingService.calculate(items)

        // Subtotal = 100
        // Descuento 5% = 5
        // Base imponible = 95
        // IVA 16% = 15.2
        // IEPS 8% = 7.6
        // Total impuestos = 22.8
        assertEquals(100.0, result.subtotal, 0.01)
        assertEquals(22.8, result.taxAmount, 0.01)
    }

    @Test
    @DisplayName("No debe aplicar impuesto a productos no gravables")
    fun testNoTaxForNonTaxableProducts() {
        val items = listOf(
            OrderItemDraft("BOOK001", "Kotlin Programming", "BOOKS", 30.0, 1, false)
        )

        val result = pricingService.calculate(items)

        // Subtotal = 30
        // Descuento 5% = 1.5
        // No aplica IVA porque taxable = false
        assertEquals(30.0, result.subtotal, 0.01)
        assertEquals(0.0, result.taxAmount, 0.01)
    }

    @Test
    @DisplayName("Debe aplicar múltiples impuestos cuando corresponda")
    fun testMultipleTaxes() {
        val items = listOf(
            OrderItemDraft("WINE001", "Red Wine Premium", "ALCOHOL", 50.0, 1, true),
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)
        )

        val result = pricingService.calculate(items)

        // Validar que se aplicaron impuestos correctamente
        assertTrue(result.taxAmount > 0)
        assertEquals(1050.0, result.subtotal, 0.01)
    }

    // ============================================
    // TESTS DE DESCUENTOS/PROMOCIONES
    // ============================================

    @Test
    @DisplayName("Debe aplicar descuento por categoría ELECTRONICS (10%)")
    fun testCategoryPromotionForElectronics() {
        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)
        )

        val result = pricingService.calculate(items)

        // Descuento general 5% = 50
        // Descuento electrónicos 10% = 100
        // Total descuento = 150
        assertEquals(150.0, result.discountAmount, 0.01)
    }

    @Test
    @DisplayName("Debe aplicar descuento general (5%) a todos los productos")
    fun testGeneralPercentagePromotion() {
        val items = listOf(
            OrderItemDraft("BOOK001", "Kotlin Programming", "BOOKS", 30.0, 1, false)
        )

        val result = pricingService.calculate(items)

        // Descuento 5% de 30 = 1.5
        assertEquals(1.5, result.discountAmount, 0.01)
    }

    @Test
    @DisplayName("Debe acumular múltiples descuentos")
    fun testMultiplePromotions() {
        val items = listOf(
            OrderItemDraft("PHONE001", "iPhone 15", "ELECTRONICS", 800.0, 1, true)
        )

        val result = pricingService.calculate(items)

        // Descuento general 5% = 40
        // Descuento electrónicos 10% = 80
        // Total = 120
        assertEquals(120.0, result.discountAmount, 0.01)
    }

    // ============================================
    // TESTS DE ORDEN (Order)
    // ============================================

    @Test
    @DisplayName("Orden debe contener cliente, items, subtotal, descuento, impuesto y total")
    fun testOrderStructure() {
        val customer = Customer("CUST001", "Juan Pérez", "juan@example.com")
        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)
        )

        checkoutUseCase.checkout(customer, items)
        val orders = orderRepository.findByCustomer("CUST001")

        assertFalse(orders.isEmpty())
        val order = orders[0]

        assertNotNull(order.id)
        assertEquals("CUST001", order.customer.id)
        assertEquals(1, order.items.size)
        assertTrue(order.subtotal > 0)
        assertTrue(order.discountAmount > 0)
        assertTrue(order.taxAmount > 0)
        assertTrue(order.total > 0)
        assertEquals(OrderStatus.CREATED, order.status)
        assertNotNull(order.createdAt)
    }

    @Test
    @DisplayName("OrderItem debe contener código, producto, categoría, precio unitario, cantidad, subtotal, impuesto y descuento")
    fun testOrderItemStructure() {
        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 2, true)
        )

        val result = pricingService.calculate(items)
        val orderItem = result.items[0]

        assertEquals("LAPTOP001", orderItem.productCode)
        assertEquals("Laptop Dell XPS", orderItem.productName)
        assertEquals("ELECTRONICS", orderItem.category)
        assertEquals(1000.0, orderItem.unitPrice, 0.01)
        assertEquals(2, orderItem.quantity)
        assertEquals(2000.0, orderItem.subtotal, 0.01)
        assertTrue(orderItem.discountAmount > 0)
        assertTrue(orderItem.taxAmount > 0)
        assertTrue(orderItem.total > 0)
        assertNotNull(orderItem.createdAt)
    }

    // ============================================
    // TESTS DE CÁLCULO TOTAL
    // ============================================

    @Test
    @DisplayName("Total debe ser = Subtotal - Descuento + Impuesto")
    fun testTotalCalculation() {
        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)
        )

        val result = pricingService.calculate(items)

        val expectedTotal = result.subtotal - result.discountAmount + result.taxAmount
        assertEquals(expectedTotal, result.total, 0.01)
    }

    @Test
    @DisplayName("Total debe calcularse correctamente con múltiples productos")
    fun testTotalWithMultipleProducts() {
        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true),
            OrderItemDraft("PHONE001", "iPhone 15", "ELECTRONICS", 800.0, 1, true),
            OrderItemDraft("WINE001", "Red Wine Premium", "ALCOHOL", 50.0, 2, true)
        )

        val result = pricingService.calculate(items)

        assertEquals(1900.0, result.subtotal, 0.01)
        val expectedTotal = result.subtotal - result.discountAmount + result.taxAmount
        assertEquals(expectedTotal, result.total, 0.01)
    }

    // ============================================
    // TESTS DE HISTORIAL DE CLIENTE
    // ============================================

    @Test
    @DisplayName("Orden debe registrarse en el historial del cliente")
    fun testOrderRegisteredInCustomerHistory() {
        val customer = Customer("CUST001", "Juan Pérez", "juan@example.com")
        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)
        )

        val pricingResult = pricingService.calculate(items)
        val order = Order.from(customer, pricingResult)
        customer.addOrder(order)

        assertEquals(1, customer.getPurchaseHistory().size)
        assertEquals(order.id, customer.getPurchaseHistory()[0].id)
    }

    @Test
    @DisplayName("Cliente debe poder tener múltiples órdenes en su historial")
    fun testMultipleOrdersInCustomerHistory() {
        val customer = Customer("CUST001", "Juan Pérez", "juan@example.com")

        // Primera orden
        val items1 = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true)
        )
        val order1 = Order.from(customer, pricingService.calculate(items1))
        customer.addOrder(order1)

        // Segunda orden
        val items2 = listOf(
            OrderItemDraft("PHONE001", "iPhone 15", "ELECTRONICS", 800.0, 1, true)
        )
        val order2 = Order.from(customer, pricingService.calculate(items2))
        customer.addOrder(order2)

        assertEquals(2, customer.getPurchaseHistory().size)
    }

    // ============================================
    // TESTS DE INTEGRACIÓN COMPLETA
    // ============================================

    @Test
    @DisplayName("Flujo completo: Carrito -> Checkout -> Orden -> Historial")
    fun testCompleteCheckoutFlow() {
        // 1. Cliente
        val customer = Customer("CUST001", "Juan Pérez", "juan@example.com")

        // 2. Agregar productos al carrito
        car.addItem(OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true))
        car.addItem(OrderItemDraft("PHONE001", "iPhone 15", "ELECTRONICS", 800.0, 1, true))

        assertFalse(car.isEmpty())
        assertEquals(2, car.getItems().size)

        // 3. Realizar checkout
        checkoutUseCase.checkout(customer, car.getItems())

        // 4. Verificar orden creada
        val orders = orderRepository.findByCustomer("CUST001")
        assertEquals(1, orders.size)

        val order = orders[0]
        assertEquals(2, order.items.size)
        assertEquals(1800.0, order.subtotal, 0.01)

        // 5. Verificar stock reducido
        assertEquals(9, productRepository.findByCode("LAPTOP001")?.stock)
        assertEquals(4, productRepository.findByCode("PHONE001")?.stock)

        // 6. Limpiar carrito
        car.clear()
        assertTrue(car.isEmpty())
    }

    @Test
    @DisplayName("Escenario real: Compra con diferentes tipos de productos y impuestos")
    fun testRealWorldScenario() {
        val customer = Customer("CUST002", "María García", "maria@example.com")

        val items = listOf(
            OrderItemDraft("LAPTOP001", "Laptop Dell XPS", "ELECTRONICS", 1000.0, 1, true),
            OrderItemDraft("WINE001", "Red Wine Premium", "ALCOHOL", 50.0, 3, true),
            OrderItemDraft("BOOK001", "Kotlin Programming", "BOOKS", 30.0, 2, false)
        )

        checkoutUseCase.checkout(customer, items)

        val orders = orderRepository.findByCustomer("CUST002")
        assertEquals(1, orders.size)

        val order = orders[0]

        // Verificar estructura completa
        assertEquals(3, order.items.size)
        assertEquals(1210.0, order.subtotal, 0.01) // 1000 + 150 + 60
        assertTrue(order.discountAmount > 0)
        assertTrue(order.taxAmount > 0)
        assertTrue(order.total > 0)
        assertEquals(OrderStatus.CREATED, order.status)

        // Verificar stock
        assertEquals(9, productRepository.findByCode("LAPTOP001")?.stock)
        assertEquals(17, productRepository.findByCode("WINE001")?.stock)
        assertEquals(13, productRepository.findByCode("BOOK001")?.stock)
    }

    @Test
    @DisplayName("Validación: Cantidad debe ser mayor a cero")
    fun testQuantityMustBeGreaterThanZero() {
        assertThrows<IllegalArgumentException> {
            OrderItemDraft("LAPTOP001", "Laptop", "ELECTRONICS", 1000.0, 0, true)
        }
    }

    @Test
    @DisplayName("Validación: Precio unitario debe ser positivo")
    fun testUnitPriceMustBePositive() {
        assertThrows<IllegalArgumentException> {
            OrderItemDraft("LAPTOP001", "Laptop", "ELECTRONICS", -100.0, 1, true)
        }
    }
}