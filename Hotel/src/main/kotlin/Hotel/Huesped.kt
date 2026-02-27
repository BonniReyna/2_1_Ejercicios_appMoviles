package Hotel

data class Huesped(
    val nombreCompleto: String,
    val documentoIdentidad: String,
    val correoElectronico: String,
    val telefonoContacto: String,
    val historialReservaciones: MutableList<Reservacion> = mutableListOf()
) {
    fun agregarReservacion(reservacion: Reservacion) {
        historialReservaciones.add(reservacion)
    }

    fun obtenerTotalReservaciones(): Int = historialReservaciones.size

    fun consultarReservacionesActivas(): List<Reservacion> {
        return historialReservaciones.filter { it.activa }
    }

    // MÉTODO NUEVO: Calcular gasto total del huésped en todas sus reservaciones
    fun calcularGastoTotal(): Double {
        return historialReservaciones.sumOf { it.calcularCostoTotal() }
    }

    override fun toString(): String {
        return """
            Huésped: $nombreCompleto
            Documento: $documentoIdentidad
            Correo: $correoElectronico
            Teléfono: $telefonoContacto
            Reservaciones registradas: ${obtenerTotalReservaciones()}
            Gasto total: $${calcularGastoTotal()}
        """.trimIndent()
    }
}