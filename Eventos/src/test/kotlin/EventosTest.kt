package Eventos

import eventos.Actividad
import eventos.Asistente
import eventos.Evento
import eventos.GestorEventos
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import java.time.LocalDate
import java.time.LocalDateTime

class EventosTest {

    private lateinit var evento: Evento
    private lateinit var gestor: GestorEventos
    private lateinit var actividad1: Actividad
    private lateinit var actividad2: Actividad
    private lateinit var actividad3: Actividad
    private lateinit var asistente1: Asistente
    private lateinit var asistente2: Asistente

    @BeforeEach
    fun setup() {
        evento = Evento(
            denominacionEvento = "KotlinConf Latinoamérica 2026",
            fechaRealizacion = LocalDate.of(2026, 6, 15),
            descripcionGeneral = "Conferencia regional sobre desarrollo móvil y backend con Kotlin"
        )

        val fechaEvento = LocalDate.of(2026, 6, 15)

        actividad1 = Actividad(
            identificador = "ACT001",
            denominacion = "Corrutinas en Kotlin: de cero a producción",
            nombrePonente = "Dr. Andrés Castaño",
            fechaHoraInicio = LocalDateTime.of(fechaEvento.year, fechaEvento.month, fechaEvento.dayOfMonth, 9, 0),
            fechaHoraFin = LocalDateTime.of(fechaEvento.year, fechaEvento.month, fechaEvento.dayOfMonth, 11, 0),
            capacidadMaxima = 30
        )

        actividad2 = Actividad(
            identificador = "ACT002",
            denominacion = "Arquitectura Limpia con Jetpack Compose",
            nombrePonente = "Dra. Valentina Ríos",
            fechaHoraInicio = LocalDateTime.of(fechaEvento.year, fechaEvento.month, fechaEvento.dayOfMonth, 10, 0),
            fechaHoraFin = LocalDateTime.of(fechaEvento.year, fechaEvento.month, fechaEvento.dayOfMonth, 12, 0),
            capacidadMaxima = 25
        )

        actividad3 = Actividad(
            identificador = "ACT003",
            denominacion = "Seguridad en APIs REST con Ktor",
            nombrePonente = "Ing. Sebastián Mora",
            fechaHoraInicio = LocalDateTime.of(fechaEvento.year, fechaEvento.month, fechaEvento.dayOfMonth, 14, 0),
            fechaHoraFin = LocalDateTime.of(fechaEvento.year, fechaEvento.month, fechaEvento.dayOfMonth, 16, 0),
            capacidadMaxima = 20
        )

        evento.agregarActividad(actividad1)
        evento.agregarActividad(actividad2)
        evento.agregarActividad(actividad3)

        gestor = GestorEventos(evento)

        asistente1 = Asistente("Ana Martínez", "ana.martinez@kotlinconf.com")
        asistente2 = Asistente("Pedro Sánchez", "pedro.sanchez@kotlinconf.com")

        gestor.registrarAsistente(asistente1)
        gestor.registrarAsistente(asistente2)
    }

    @Test
    fun `test crear actividad con datos correctos`() {
        assertEquals("ACT001", actividad1.identificador)
        assertEquals("Corrutinas en Kotlin: de cero a producción", actividad1.denominacion)
        assertEquals(30, actividad1.capacidadMaxima)
        assertTrue(actividad1.tieneVacantesDisponibles)
        assertEquals(0, actividad1.totalParticipantesInscritos)
    }

    @Test
    fun `test inscripcion exitosa en actividad`() {
        val resultado = gestor.inscribirAsistenteEnActividad(asistente1, "ACT001")

        assertTrue(resultado.isSuccess)
        assertEquals(1, actividad1.totalParticipantesInscritos)
        assertTrue(asistente1.estaInscritoEn(actividad1))
        assertEquals(29, actividad1.vacantesDisponibles)
    }

    @Test
    fun `test evitar inscripcion en actividades solapadas`() {
        gestor.inscribirAsistenteEnActividad(asistente1, "ACT001")

        val resultado = gestor.inscribirAsistenteEnActividad(asistente1, "ACT002")

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull()?.message?.contains("Conflicto de horario") == true)
        assertFalse(asistente1.estaInscritoEn(actividad2))
    }

    @Test
    fun `test verificar solapamiento de actividades`() {
        assertTrue(actividad1.seSOLAPACon(actividad2))
        assertFalse(actividad1.seSOLAPACon(actividad3))
    }

    @Test
    fun `test validar cupo maximo por actividad`() {
        val actividadExclusiva = Actividad(
            identificador = "ACT004",
            denominacion = "Workshop: Multiplatform con KMP",
            nombrePonente = "Ing. Lucía Fernández",
            fechaHoraInicio = LocalDateTime.of(2026, 6, 15, 17, 0),
            fechaHoraFin = LocalDateTime.of(2026, 6, 15, 18, 0),
            capacidadMaxima = 2
        )
        evento.agregarActividad(actividadExclusiva)

        val res1 = gestor.inscribirAsistenteEnActividad(asistente1, "ACT004")
        assertTrue(res1.isSuccess)

        val res2 = gestor.inscribirAsistenteEnActividad(asistente2, "ACT004")
        assertTrue(res2.isSuccess)

        val asistente3 = Asistente("Luis Gómez", "luis.gomez@kotlinconf.com")
        gestor.registrarAsistente(asistente3)
        val res3 = gestor.inscribirAsistenteEnActividad(asistente3, "ACT004")

        assertTrue(res3.isFailure)
        assertTrue(res3.exceptionOrNull()?.message?.contains("no tiene vacantes disponibles") == true)
        assertEquals(2, actividadExclusiva.totalParticipantesInscritos)
        assertFalse(actividadExclusiva.tieneVacantesDisponibles)
    }

    @Test
    fun `test mostrar cronograma por asistente`() {
        gestor.inscribirAsistenteEnActividad(asistente1, "ACT001")
        gestor.inscribirAsistenteEnActividad(asistente1, "ACT003")

        val cronograma = gestor.obtenerCronogramaPorAsistente(asistente1.correoElectronico)

        assertEquals(2, cronograma.size)
        assertEquals("ACT001", cronograma[0].identificador)
        assertEquals("ACT003", cronograma[1].identificador)
    }

    @Test
    fun `test mostrar asistentes por actividad`() {
        gestor.inscribirAsistenteEnActividad(asistente1, "ACT001")
        gestor.inscribirAsistenteEnActividad(asistente2, "ACT001")

        val asistentes = gestor.obtenerAsistentesPorActividad("ACT001")

        assertEquals(2, asistentes.size)
        assertTrue(asistentes.any { it.correoElectronico == "ana.martinez@kotlinconf.com" })
        assertTrue(asistentes.any { it.correoElectronico == "pedro.sanchez@kotlinconf.com" })
    }

    @Test
    fun `test cancelar inscripcion libera cupo`() {
        val resultado = gestor.inscribirAsistenteEnActividad(asistente1, "ACT001")
        val inscripcion = resultado.getOrNull()!!

        assertEquals(1, actividad1.totalParticipantesInscritos)
        assertTrue(asistente1.estaInscritoEn(actividad1))

        val cancelada = gestor.cancelarInscripcion(inscripcion)

        assertTrue(cancelada)
        assertEquals(0, actividad1.totalParticipantesInscritos)
        assertFalse(asistente1.estaInscritoEn(actividad1))
        assertFalse(inscripcion.estaConfirmada)
    }

    @Test
    fun `test inscripcion multiple`() {
        val asistente3 = Asistente("Laura Torres", "laura.torres@kotlinconf.com")
        gestor.registrarAsistente(asistente3)

        val resultados = gestor.inscribirEnMultiplesActividades(
            asistente3,
            listOf("ACT001", "ACT003")
        )

        assertEquals(2, resultados.size)
        assertTrue(resultados.all { it.isSuccess })
        assertEquals(2, asistente3.totalActividadesProgramadas)
    }

    @Test
    fun `test cronograma general del evento ordenado`() {
        val cronograma = evento.obtenerCronogramaGeneral()

        assertEquals(3, cronograma.size)
        assertEquals("ACT001", cronograma[0].identificador)
        assertEquals("ACT002", cronograma[1].identificador)
        assertEquals("ACT003", cronograma[2].identificador)
    }

    @Test
    fun `test generar reporte completo`() {
        gestor.inscribirAsistenteEnActividad(asistente1, "ACT001")
        gestor.inscribirAsistenteEnActividad(asistente2, "ACT003")

        val reporte = gestor.generarReporteCompleto()

        assertTrue(reporte.contains("KotlinConf Latinoamérica 2026"))
        assertTrue(reporte.contains("ESTADÍSTICAS"))
        assertTrue(reporte.contains("CRONOGRAMA GENERAL"))
    }
}