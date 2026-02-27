package eventos

class GestorEventos(
    val evento: Evento
) {
    private val registroDeInscripciones = mutableListOf<Inscripcion>()
    private val participantesRegistrados = mutableMapOf<String, Asistente>()

    // si el asistente ya existe lo devuelvo, si no lo registro por primera vez
    fun registrarAsistente(asistente: Asistente): Asistente {
        return participantesRegistrados.getOrPut(asistente.correoElectronico) { asistente }
    }

    // valido tres cosas antes de inscribir: que exista la actividad, que haya cupo y que no haya solapamiento
    fun inscribirAsistenteEnActividad(
        asistente: Asistente,
        identificadorActividad: String
    ): Result<Inscripcion> {
        val actividad = evento.buscarActividadPorIdentificador(identificadorActividad)
            ?: return Result.failure(Exception("Actividad no encontrada: $identificadorActividad"))

        if (!actividad.tieneVacantesDisponibles) {
            return Result.failure(Exception("La actividad '${actividad.denominacion}' no tiene vacantes disponibles"))
        }

        if (asistente.estaInscritoEn(actividad)) {
            return Result.failure(Exception("${asistente.nombreCompleto} ya está inscrito en '${actividad.denominacion}'"))
        }

        if (asistente.tieneActividadesSolapadasCon(actividad)) {
            val actividadesSolapadas = asistente.obtenerActividadesSolapadasCon(actividad)
            val denominacionesSolapadas = actividadesSolapadas.joinToString(", ") { it.denominacion }
            return Result.failure(
                Exception("Conflicto de horario: '${actividad.denominacion}' se solapa con: $denominacionesSolapadas")
            )
        }

        actividad.inscribirAsistente(asistente.correoElectronico)
        asistente.agregarActividad(actividad)

        val nuevaInscripcion = Inscripcion(asistente, actividad)
        registroDeInscripciones.add(nuevaInscripcion)

        return Result.success(nuevaInscripcion)
    }

    // proceso cada actividad por separado para que un fallo no cancele las demás
    fun inscribirEnMultiplesActividades(
        asistente: Asistente,
        listaIdentificadoresActividad: List<String>
    ): List<Result<Inscripcion>> {
        return listaIdentificadoresActividad.map { identificadorActividad ->
            inscribirAsistenteEnActividad(asistente, identificadorActividad)
        }
    }

    // solo cancelo si la inscripción existe y está confirmada
    fun cancelarInscripcion(inscripcion: Inscripcion): Boolean {
        if (registroDeInscripciones.contains(inscripcion) && inscripcion.estaConfirmada) {
            inscripcion.cancelar()
            inscripcion.actividad.darDeBajaAsistente(inscripcion.asistente.correoElectronico)
            inscripcion.asistente.removerActividad(inscripcion.actividad)
            return true
        }
        return false
    }

    // devuelvo el cronograma ordenado de un asistente buscándolo por correo
    fun obtenerCronogramaPorAsistente(correoElectronico: String): List<Actividad> {
        val asistente = participantesRegistrados[correoElectronico] ?: return emptyList()
        return asistente.obtenerCronogramaOrdenado()
    }

    // filtro los asistentes registrados que estén inscritos en esa actividad específica
    fun obtenerAsistentesPorActividad(identificadorActividad: String): List<Asistente> {
        val actividad = evento.buscarActividadPorIdentificador(identificadorActividad) ?: return emptyList()
        return participantesRegistrados.values
            .filter { it.estaInscritoEn(actividad) }
            .sortedBy { it.nombreCompleto }
    }

    // reporte general que consolida todo: estadísticas, cronograma e inscripciones activas
    fun generarReporteCompleto(): String {
        return buildString {
            appendLine("═══════════════════════════════════════════")
            appendLine("📊 REPORTE COMPLETO DEL EVENTO")
            appendLine("═══════════════════════════════════════════")
            appendLine(evento.toString())
            appendLine()

            appendLine("📈 ESTADÍSTICAS:")
            evento.obtenerEstadisticas().forEach { (clave, valor) ->
                appendLine("  • $clave: $valor")
            }
            appendLine()

            appendLine("📅 CRONOGRAMA GENERAL:")
            evento.obtenerCronogramaGeneral().forEachIndexed { index, actividad ->
                appendLine("${index + 1}. ${actividad.denominacion} - ${actividad.fechaHoraInicio} a ${actividad.fechaHoraFin}")
            }
            appendLine()

            appendLine("👥 TOTAL DE PARTICIPANTES REGISTRADOS: ${participantesRegistrados.size}")
            appendLine("📝 TOTAL DE INSCRIPCIONES ACTIVAS: ${registroDeInscripciones.count { it.estaConfirmada }}")
            appendLine("═══════════════════════════════════════════")
        }
    }

    // útil para mostrar en la UI qué actividades aún tienen lugar disponible
    fun buscarActividadesConVacantes(): List<Actividad> {
        return evento.actividadesRegistradas.filter { it.tieneVacantesDisponibles }
    }

    // devuelvo solo las inscripciones que no fueron canceladas
    fun obtenerInscripcionesActivas(): List<Inscripcion> {
        return registroDeInscripciones.filter { it.estaConfirmada }
    }

    // nuevo: me permite identificar qué asistentes están más comprometidos con el evento
    fun obtenerParticipantesConAgendaCompleta(): List<Asistente> {
        return participantesRegistrados.values
            .filter { it.totalActividadesProgramadas > 1 }
            .sortedByDescending { it.totalActividadesProgramadas }
    }
}