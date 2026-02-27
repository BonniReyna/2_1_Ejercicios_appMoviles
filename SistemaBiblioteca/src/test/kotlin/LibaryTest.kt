
data class LibraryTest(
    val testName: String,
    val library: Library,
    val system: LibrarySystem
) {
    fun runAllTests() {
        println("=== Ejecutando: $testName ===\n")

        testAddBook()
        testAddUser()
        testBorrowBook()
        testBorrowLimit()
        testAvailableBooks()
        testAlreadyLoaned()

        println("\n=== Todas las pruebas completadas ===")
    }

    private fun testAddBook() {
        println("1. Probando agregar libro...")
        val book = Book("1984", "George Orwell", "12345")
        library.addBook(book)

        val books = library.getBooks()
        assert(books.size == 1) { "Debería tener 1 libro" }
        assert(books.contains(book)) { "Debería contener el libro agregado" }
        println("✓ Libro agregado correctamente: ${book.title}")
    }

    private fun testAddUser() {
        println("\n2. Probando agregar usuario...")
        val user = User(1, "Ana García")
        library.addUser(user)

        val users = library.getUsers()
        assert(users.size == 1) { "Debería tener 1 usuario" }
        println("✓ Usuario agregado correctamente: ${user.name}")
    }

    private fun testBorrowBook() {
        println("\n3. Probando préstamo de libro...")
        val user = User(2, "Carlos López")
        val book = Book("El Quijote", "Cervantes", "67890")

        library.addUser(user)
        library.addBook(book)

        system.borrowBook(user, book)

        val activeLoans = library.getActiveLoans()
        assert(activeLoans.size == 1) { "Debería tener 1 préstamo activo" }
        assert(activeLoans[0].book == book) { "El préstamo debería ser del libro correcto" }
        assert(activeLoans[0].user == user) { "El préstamo debería ser del usuario correcto" }
        println("✓ Préstamo realizado correctamente")
        println("  Usuario: ${user.name}")
        println("  Libro: ${book.title}")
    }

    private fun testBorrowLimit() {
        println("\n4. Probando límite de préstamos...")
        val user = User(3, "María Rodríguez")
        library.addUser(user)

        // Agregar 3 libros
        val books = listOf(
            Book("Libro A", "Autor A", "A001"),
            Book("Libro B", "Autor B", "A002"),
            Book("Libro C", "Autor C", "A003")
        )

        books.forEach { library.addBook(it) }

        // Prestar 3 libros (máximo permitido)
        books.forEach { system.borrowBook(user, it) }

        val activeLoans = library.getActiveLoans()
        assert(activeLoans.size == 3) { "Debería tener 3 préstamos activos" }

        // Intentar prestar un 4to libro (debería fallar)
        val book4 = Book("Libro D", "Autor D", "A004")
        library.addBook(book4)

        try {
            system.borrowBook(user, book4)
            error("Debería haber fallado por límite excedido")
        } catch (e: IllegalStateException) {
            assert(e.message?.contains("loan limit") == true) { "Mensaje de error incorrecto" }
            println("✓ Límite de préstamos funciona correctamente")
            println("  Usuario alcanzó el límite de 3 préstamos")
        }
    }

    private fun testAvailableBooks() {
        println("\n5. Probando libros disponibles...")
        val user = User(4, "Pedro Sánchez")
        val books = listOf(
            Book("Disponible 1", "Autor 1", "D001"),
            Book("Disponible 2", "Autor 2", "D002"),
            Book("Prestado", "Autor 3", "D003")
        )

        library.addUser(user)
        books.forEach { library.addBook(it) }

        // Prestar un libro
        system.borrowBook(user, books[2])

        val disponibles = library.getAvailableBooks()
        assert(disponibles.size == 2) { "Debería haber 2 libros disponibles" }
        assert(disponibles.containsAll(books.take(2))) { "Los libros incorrectos están disponibles" }

        println("✓ Libros disponibles correctos:")
        disponibles.forEach { println("  - ${it.title}") }
    }

    private fun testAlreadyLoaned() {
        println("\n6. Probando libro ya prestado...")
        val user1 = User(5, "Laura Martínez")
        val user2 = User(6, "David Gómez")
        val book = Book("Un solo ejemplar", "Autor Único", "U001")

        library.addUser(user1)
        library.addUser(user2)
        library.addBook(book)

        // User1 pide el libro
        system.borrowBook(user1, book)

        // User2 intenta pedir el mismo libro
        try {
            system.borrowBook(user2, book)
            error("Debería haber fallado por libro ya prestado")
        } catch (e: IllegalStateException) {
            assert(e.message?.contains("already loaned") == true) { "Mensaje de error incorrecto" }
            println("✓ Validación de libro ya prestado funciona")
            println("  ${user2.name} no puede pedir un libro ya prestado")
        }
    }
}

// Función principal para ejecutar las pruebas
fun main() {
    println("=== SISTEMA DE BIBLIOTECA - PRUEBAS ===\n")

    val library = Library()
    val system = LibrarySystem(library)

    val tester = LibraryTest(
        testName = "Pruebas del Sistema de Biblioteca",
        library = library,
        system = system
    )

    tester.runAllTests()

    // Mostrar estado final
    println("\n=== ESTADO FINAL DEL SISTEMA ===")
    println("Total libros: ${library.getBooks().size}")
    println("Total usuarios: ${library.getUsers().size}")
    println("Préstamos activos: ${library.getActiveLoans().size}")
    println("Libros disponibles: ${library.getAvailableBooks().size}")
}