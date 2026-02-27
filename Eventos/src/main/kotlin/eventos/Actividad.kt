package eventos

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class Actividad(
    val identificador: String,
    val denominacion: String,
    val nombrePonente: String,
    val fechaHoraInicio: LocalDateTime,
    val fechaHoraFin: LocalDateTime,
    val capacidadMaxima: Int,
    private val _participantesInscritos: MutableSet<String> = mutableSetOf()
) {
    // expongo los inscritos como Set para que nadie los modifique desde afuera
    val participantesInscritos: Set<String> get() = _participantesInscritos.toSet()

    // cuántos hay anotados hasta ahora
    val totalParticipantesInscritos: Int get() = _participantesInscritos.size

    // cuántos lugares quedan libres
    val vacantesDisponibles: Int get() = capacidadMaxima - totalParticipantesInscritos

    // esto lo uso para no tener que calcular el cupo cada vez que necesito saber si hay lugar
    val tieneVacantesDisponibles: Boolean get() = totalParticipantesInscritos < capacidadMaxima

    init {
        // no tiene sentido que una actividad termine antes de empezar
        require(fechaHoraFin.isAfter(fechaHoraInicio)) {
            "La fecha/hora de fin debe ser posterior a la fecha/hora de inicio"
        }
        // capacidad 0 no tiene lógica en este contexto
        require(capacidadMaxima > 0) {
            "La capacidad máxima debe ser mayor a 0"
        }
    }

    // dos actividades se solapan si ninguna termina antes de que empiece la otra
    fun seSOLAPACon(otraActividad: Actividad): Boolean {
        return !(fechaHoraFin.isBefore(otraActividad.fechaHoraInicio) ||
                fechaHoraInicio.isAfter(otraActividad.fechaHoraFin) ||
                fechaHoraFin.isEqual(otraActividad.fechaHoraInicio) ||
                fechaHoraInicio.isEqual(otraActividad.fechaHoraFin))
    }

    // solo el gestor debería llamar esto, por eso es internal
    internal fun inscribirAsistente(correoElectronicoAsistente: String): Boolean {
        return if (tieneVacantesDisponibles) {
            _participantesInscritos.add(correoElectronicoAsistente)
        } else {
            false
        }
    }

    // igual que inscribir, solo el gestor maneja las bajas
    internal fun darDeBajaAsistente(correoElectronicoAsistente: String): Boolean {
        return _participantesInscritos.remove(correoElectronicoAsistente)
    }

    // útil para validar antes de intentar inscribir de nuevo
    fun estaInscrito(correoElectronicoAsistente: String): Boolean {
        return _participantesInscritos.contains(correoElectronicoAsistente)
    }

    // lo necesito para mostrar info de duración en reportes
    fun duracionEnMinutos(): Long {
        return java.time.Duration.between(fechaHoraInicio, fechaHoraFin).toMinutes()
    }

    // me sirve para saber qué tan llena está la actividad, útil para reportes o dashboards
    fun obtenerPorcentajeOcupacion(): Double {
        return (totalParticipantesInscritos.toDouble() / capacidadMaxima.toDouble()) * 100.0
    }

    override fun toString(): String {
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        return """
            📌 $denominacion
            👤 Ponente: $nombrePonente
            ⏰ ${fechaHoraInicio.format(formatter)} - ${fechaHoraFin.format(formatter)}
            👥 Inscritos: $totalParticipantesInscritos/$capacidadMaxima
            🪑 Vacantes disponibles: $vacantesDisponibles
            📊 Ocupación: ${"%.1f".format(obtenerPorcentajeOcupacion())}%
        """.trimIndent()
    }
}