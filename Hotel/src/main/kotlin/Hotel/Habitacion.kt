package Hotel

data class Habitacion(
    val numeroHabitacion: Int,
    val categoriaHabitacion: TipoHabitacion,
    val tarifaNocturna: Double,
    var estadoDisponibilidad: Boolean = true
) {

    fun estaDisponible(): Boolean = estadoDisponibilidad

    fun ocupar() {
        estadoDisponibilidad = false
    }

    fun liberar() {
        estadoDisponibilidad = true
    }

    override fun toString(): String {
        val estadoActual = if (estadoDisponibilidad) "Disponible" else "Ocupada"
        return "Habitación #$numeroHabitacion - $categoriaHabitacion - $$tarifaNocturna/noche - $estadoActual"
    }
}