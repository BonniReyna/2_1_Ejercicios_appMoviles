package eventos

import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class Evento(
    val denominacionEvento: String,
    val fechaRealizacion: LocalDate,
    val descripcionGeneral: String = "",
    private val _actividadesRegistradas: MutableList<Actividad> = mutableListOf()
) {
    // nadie modifica la lista de actividades desde afuera
    val actividadesRegistradas: List<Actividad> get() = _actividadesRegistradas.toList()

    // no permito duplicados por identificador, cada actividad debe ser única en el evento
    fun agregarActividad(actividad: Actividad) {
        require(!_actividadesRegistradas.any { it.identificador == actividad.identificador }) {
            "Ya existe una actividad con el identificador: ${actividad.identificador}"
        }
        _actividadesRegistradas.add(actividad)
    }

    // busco por identificador cuando necesito operar sobre una actividad específica
    fun buscarActividadPorIdentificador(identificadorActividad: String): Actividad? {
        return _actividadesRegistradas.find { it.identificador == identificadorActividad }
    }

    // útil para filtrar el cronograma por ponente en la vista del evento
    fun obtenerActividadesPorPonente(nombrePonente: String): List<Actividad> {
        return _actividadesRegistradas.filter {
            it.nombrePonente.equals(nombrePonente, ignoreCase = true)
        }
    }

    // ordeno por fechaHoraInicio para mostrar el programa del día en orden cronológico
    fun obtenerCronogramaGeneral(): List<Actividad> {
        return _actividadesRegistradas.sortedBy { it.fechaHoraInicio }
    }

    // armo el resumen general del evento, lo uso para reportes y dashboards
    fun obtenerEstadisticas(): Map<String, Any> {
        return mapOf(
            "totalActividades" to _actividadesRegistradas.size,
            "totalVacantes" to _actividadesRegistradas.sumOf { it.capacidadMaxima },
            "totalInscritos" to _actividadesRegistradas.sumOf { it.totalParticipantesInscritos },
            "vacantesDisponibles" to _actividadesRegistradas.sumOf { it.vacantesDisponibles },
            "actividadesLlenas" to _actividadesRegistradas.count { !it.tieneVacantesDisponibles },
            "porcentajeOcupacionGeneral" to calcularPorcentajeOcupacionGeneral()
        )
    }

    // cálculo interno que uso solo en obtenerEstadisticas
    private fun calcularPorcentajeOcupacionGeneral(): Double {
        val totalVacantes = _actividadesRegistradas.sumOf { it.capacidadMaxima }
        val totalInscritos = _actividadesRegistradas.sumOf { it.totalParticipantesInscritos }
        return if (totalVacantes > 0) (totalInscritos.toDouble() / totalVacantes) * 100 else 0.0
    }

    // nuevo: me ayuda a identificar cuál actividad tuvo más demanda relativa al cupo
    fun obtenerActividadMasDemandada(): Actividad? {
        return _actividadesRegistradas.maxByOrNull { it.obtenerPorcentajeOcupacion() }
    }

    override fun toString(): String {
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        return """
            🎉 Evento: $denominacionEvento
            📅 Fecha: ${fechaRealizacion.format(formatter)}
            📝 $descripcionGeneral
            🎯 Total de actividades: ${_actividadesRegistradas.size}
        """.trimIndent()
    }
}