import java.time.LocalDate

class LibrarySystem(
    private val library: Library
) {

    private val MAX_LOANS = 3

    fun borrowBook(user: User, book: Book) {

        val activeLoans = library.getLoans().filter { it.isActive() }

        if (activeLoans.any { it.book == book }) {
            error("library.Book $book already loaned")
        }

        val userActiveLoanCount = activeLoans.count { it.user == user }

        if (userActiveLoanCount >= MAX_LOANS) {
            error("library.User ${user.name} reached loan limit")
        }

        library.addLoan(
            Loan(
                book, user,
                loanDate = LocalDate.now(),
                returnDate = null
            ))

    }
}
