class Library{

    private val books = mutableListOf<Book>()
    private val users = mutableListOf<User>()
    private val loans = mutableListOf<Loan>()

    fun addBook(book: Book) = books.add(book)
    fun addUser(user: User) = users.add(user)
    fun addLoan(loan: Loan) = loans.add(loan)

    fun getBooks(): List<Book> = books.toList()
    fun getUsers(): List<User> = users.toList()
    fun getLoans(): List<Loan> = loans.toList()
    fun getActiveLoans(): List<Loan> = loans.filter { it.isActive() }

    fun getBooksOnLoan(): List<Book> =
        getActiveLoans().map { it.book }

    fun getAvailableBooks(): List<Book> {
        val booksOnLoan = getBooksOnLoan()
        return books.filter { it !in booksOnLoan }
    }
}