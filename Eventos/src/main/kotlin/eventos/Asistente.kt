package eventos

data class Asistente(
    val nombreCompleto: String,
    val correoElectronico: String,
    private val _actividadesProgramadas: MutableList<Actividad> = mutableListOf()
) {
    // nadie debería modificar esta lista desde afuera
    val actividadesProgramadas: List<Actividad> get() = _actividadesProgramadas.toList()

    // cuántas actividades lleva inscritas este asistente
    val totalActividadesProgramadas: Int get() = _actividadesProgramadas.size

    init {
        // validación básica, al menos que tenga una @
        require(correoElectronico.contains("@")) {
            "El correo electrónico debe tener un formato válido"
        }
    }

    // solo el gestor agrega actividades, por eso es internal
    internal fun agregarActividad(actividadObjetivo: Actividad) {
        if (!_actividadesProgramadas.contains(actividadObjetivo)) {
            _actividadesProgramadas.add(actividadObjetivo)
        }
    }

    // igual que agregar, la baja la maneja el gestor
    internal fun removerActividad(actividadObjetivo: Actividad) {
        _actividadesProgramadas.remove(actividadObjetivo)
    }

    // antes de inscribir hay que revisar que no choque con algo que ya tiene
    fun tieneActividadesSolapadasCon(nuevaActividad: Actividad): Boolean {
        return _actividadesProgramadas.any { it.seSOLAPACon(nuevaActividad) }
    }

    // me sirve para decirle al asistente exactamente qué actividades chocan
    fun obtenerActividadesSolapadasCon(actividadObjetivo: Actividad): List<Actividad> {
        return _actividadesProgramadas.filter { it.seSOLAPACon(actividadObjetivo) }
    }

    // lo uso para no inscribir dos veces a alguien en la misma actividad
    fun estaInscritoEn(actividadObjetivo: Actividad): Boolean {
        return _actividadesProgramadas.contains(actividadObjetivo)
    }

    // ordeno por fechaHoraInicio para mostrar el cronograma del día en orden
    fun obtenerCronogramaOrdenado(): List<Actividad> {
        return _actividadesProgramadas.sortedBy { it.fechaHoraInicio }
    }

    // útil para generar un resumen de participación del asistente en reportes
    fun obtenerResumenParticipacion(): String {
        val totalMinutos = _actividadesProgramadas.sumOf { it.duracionEnMinutos() }
        val horas = totalMinutos / 60
        val minutos = totalMinutos % 60
        return """
            Resumen de participación de $nombreCompleto:
            - Actividades programadas: $totalActividadesProgramadas
            - Tiempo total de formación: ${horas}h ${minutos}min
        """.trimIndent()
    }

    override fun toString(): String {
        return """
            👤 $nombreCompleto
            📧 $correoElectronico
            📅 Actividades programadas: $totalActividadesProgramadas
        """.trimIndent()
    }
}