package Hotel

import java.time.LocalDate

class Hotel(
    val nombreEstablecimiento: String,
    private val inventarioHabitaciones: MutableList<Habitacion> = mutableListOf(),
    private val registroReservaciones: MutableList<Reservacion> = mutableListOf()
) {

    // Agregar habitación al inventario del hotel
    fun registrarHabitacion(habitacion: Habitacion) {
        inventarioHabitaciones.add(habitacion)
    }

    // Verificar disponibilidad de una habitación en un rango de fechas
    fun verificarDisponibilidad(
        numeroHabitacion: Int,
        fechaEntrada: LocalDate,
        fechaSalida: LocalDate
    ): Boolean {
        val habitacion = inventarioHabitaciones.find { it.numeroHabitacion == numeroHabitacion }
            ?: return false

        if (!habitacion.estadoDisponibilidad) return false

        return registroReservaciones
            .filter { it.habitacion.numeroHabitacion == numeroHabitacion && it.activa }
            .none { reservacion ->
                !(fechaSalida.isBefore(reservacion.fechaEntrada) ||
                        fechaEntrada.isAfter(reservacion.fechaSalida))
            }
    }

    // Crear una nueva reservación
    fun crearReservacion(
        numeroHabitacion: Int,
        huesped: Huesped,
        fechaEntrada: LocalDate,
        fechaSalida: LocalDate
    ): Result<Reservacion> {
        val habitacion = inventarioHabitaciones.find { it.numeroHabitacion == numeroHabitacion }
            ?: return Result.failure(Exception("Habitación no encontrada en el sistema"))

        if (!verificarDisponibilidad(numeroHabitacion, fechaEntrada, fechaSalida)) {
            return Result.failure(Exception("Habitación no disponible para el período solicitado"))
        }

        val nuevaReservacion = Reservacion(habitacion, huesped, fechaEntrada, fechaSalida)
        registroReservaciones.add(nuevaReservacion)
        huesped.agregarReservacion(nuevaReservacion)
        habitacion.ocupar()

        return Result.success(nuevaReservacion)
    }

    // Cancelar una reservación existente
    fun cancelarReservacion(reservacion: Reservacion): Boolean {
        return if (registroReservaciones.contains(reservacion) && reservacion.activa) {
            reservacion.cancelar()
            true
        } else {
            false
        }
    }

    // Obtener todas las habitaciones disponibles
    fun consultarHabitacionesDisponibles(): List<Habitacion> {
        return inventarioHabitaciones.filter { it.estadoDisponibilidad }
    }

    // Obtener reservaciones activas
    fun consultarReservacionesActivas(): List<Reservacion> {
        return registroReservaciones.filter { it.activa }
    }

    // Buscar habitaciones disponibles por categoría
    fun buscarHabitacionesPorCategoria(categoria: TipoHabitacion): List<Habitacion> {
        return inventarioHabitaciones.filter {
            it.categoriaHabitacion == categoria && it.estadoDisponibilidad
        }
    }

    // MÉTODO NUEVO: Calcular ingresos proyectados de reservaciones activas
    fun calcularIngresosProyectados(): Double {
        return registroReservaciones
            .filter { it.activa }
            .sumOf { it.calcularCostoTotal() }
    }

    override fun toString(): String {
        return """
            Hotel: $nombreEstablecimiento
            Estadísticas:
            - Total de habitaciones: ${inventarioHabitaciones.size}
            - Habitaciones disponibles: ${consultarHabitacionesDisponibles().size}
            - Reservaciones activas: ${consultarReservacionesActivas().size}
            - Ingresos proyectados: $${calcularIngresosProyectados()}
        """.trimIndent()
    }
}