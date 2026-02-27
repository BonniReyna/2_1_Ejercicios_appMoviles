package eventos

import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

data class Inscripcion(
    val asistente: Asistente,
    val actividad: Actividad,
    val fechaHoraRegistro: LocalDateTime = LocalDateTime.now(),
    var estaConfirmada: Boolean = true
) {
    // simplemente pongo el flag en false, el gestor se encarga del resto
    fun cancelar() {
        estaConfirmada = false
    }

    // me sirve para saber cuánto tiempo lleva registrada esta inscripción
    // útil si en algún momento quiero aplicar políticas de cancelación por tiempo
    fun obtenerAntiguedadEnDias(): Long {
        return ChronoUnit.DAYS.between(fechaHoraRegistro, LocalDateTime.now())
    }

    override fun toString(): String {
        val estadoInscripcion = if (estaConfirmada) "✅ Confirmada" else "❌ Cancelada"
        return """
            Inscripción $estadoInscripcion
            - Asistente: ${asistente.nombreCompleto}
            - Actividad: ${actividad.denominacion}
            - Fecha de registro: $fechaHoraRegistro
        """.trimIndent()
    }
}