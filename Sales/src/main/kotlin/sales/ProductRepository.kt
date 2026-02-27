package main.kotlin.sales

interface ProductRepository {
    fun findByCode(code: String): Product?
    fun findAll(): List<Product>
    fun save(product: Product)
    fun update(product: Product)
}