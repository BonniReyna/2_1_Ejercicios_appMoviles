package Hotel

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class Reservacion(
    val habitacion: Habitacion,
    val huesped: Huesped,
    val fechaEntrada: LocalDate,
    val fechaSalida: LocalDate,
    val codigoConfirmacion: String = generarCodigoConfirmacion(),
    var estadoReservacion: Boolean = true
) {
    companion object {
        private var contadorReservaciones = 1000

        fun generarCodigoConfirmacion(): String {
            contadorReservaciones++
            return "RES-$contadorReservaciones"
        }
    }

    val activa: Boolean
        get() = estadoReservacion

    init {
        require(fechaSalida.isAfter(fechaEntrada)) {
            "La fecha de salida debe ser posterior a la fecha de entrada"
        }
    }

    fun calcularNochesEstadia(): Long {
        return ChronoUnit.DAYS.between(fechaEntrada, fechaSalida)
    }

    fun calcularCostoTotal(): Double {
        val totalNoches = calcularNochesEstadia()
        return totalNoches * habitacion.tarifaNocturna * habitacion.categoriaHabitacion.multiplicador
    }

    fun cancelar() {
        if (estadoReservacion) {
            estadoReservacion = false
            habitacion.liberar()
        }
    }

    // MÉTODO NUEVO: Verificar si la reservación corresponde a una fecha específica
    fun incluyeFecha(fecha: LocalDate): Boolean {
        return !fecha.isBefore(fechaEntrada) && !fecha.isAfter(fechaSalida)
    }

    override fun toString(): String {
        val estadoActual = if (estadoReservacion) "Activa" else "Cancelada"
        return """
            Reservación [$estadoActual]
            - Código: $codigoConfirmacion
            - Huésped: ${huesped.nombreCompleto}
            - Habitación: #${habitacion.numeroHabitacion} (${habitacion.categoriaHabitacion})
            - Entrada: $fechaEntrada | Salida: $fechaSalida
            - Noches: ${calcularNochesEstadia()} | Costo Total: $${String.format("%.2f", calcularCostoTotal())}
        """.trimIndent()
    }
}