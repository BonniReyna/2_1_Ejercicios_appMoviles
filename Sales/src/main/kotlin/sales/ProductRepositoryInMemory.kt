package main.kotlin.sales

class ProductRepositoryInMemory : ProductRepository {

    private val products = mutableMapOf<String, Product>()

    override fun findByCode(code: String): Product? =
        products[code]

    override fun findAll(): List<Product> =
        products.values.toList()

    override fun save(product: Product) {
        require(!products.containsKey(product.code)) {
            "Product with code ${product.code} already exists"
        }
        products[product.code] = product
    }

    override fun update(product: Product) {
        require(products.containsKey(product.code)) {
            "Product with code ${product.code} not found"
        }
        products[product.code] = product
    }
}
