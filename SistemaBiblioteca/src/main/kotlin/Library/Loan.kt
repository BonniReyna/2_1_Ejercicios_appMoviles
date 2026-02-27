import java.time.LocalDate

data class Loan(val book: Book,
                val user: User,
                val loanDate: LocalDate,
                var returnDate: LocalDate?=null,
){
    fun isActive(): Boolean = returnDate == null
}