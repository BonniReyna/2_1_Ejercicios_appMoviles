package Hotel

enum class TipoHabitacion(
    val multiplicador: Double,
    val capacidadMaxima: Int,
    val descripcionOficial: String
) {
    INDIVIDUAL(
        multiplicador = 1.0,
        capacidadMaxima = 1,
        descripcionOficial = "Habitación Individual"
    ),
    DOBLE(
        multiplicador = 1.5,
        capacidadMaxima = 2,
        descripcionOficial = "Habitación Doble"
    ),
    SUITE(
        multiplicador = 2.5,
        capacidadMaxima = 3,
        descripcionOficial = "Suite de Lujo"
    ),
    PRESIDENCIAL(
        multiplicador = 4.0,
        capacidadMaxima = 6,
        descripcionOficial = "Suite Presidencial"
    );

    // Calcular tarifa final dado un precio base
    fun calcularTarifaFinal(tarifaBase: Double): Double {
        return tarifaBase * multiplicador
    }

    // MÉTODO NUEVO: Verificar si la categoría admite una cantidad de huéspedes
    fun admiteCapacidad(cantidadHuespedes: Int): Boolean {
        return cantidadHuespedes in 1..capacidadMaxima
    }

    fun obtenerDescripcionCompleta(): String {
        return "$descripcionOficial - Capacidad: $capacidadMaxima persona(s) - Multiplicador: x$multiplicador"
    }
}