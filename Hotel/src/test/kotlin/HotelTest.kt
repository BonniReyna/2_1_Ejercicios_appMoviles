import Hotel.Hotel
import Hotel.Habitacion
import Hotel.Huesped
import Hotel.TipoHabitacion
import Hotel.Reservacion
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import java.time.LocalDate

class HotelTest {

    private lateinit var hotel: Hotel
    private lateinit var habitacion1: Habitacion
    private lateinit var habitacion2: Habitacion
    private lateinit var huesped1: Huesped
    private lateinit var huesped2: Huesped

    @BeforeEach
    fun setup() {
        hotel = Hotel("Grand Fiesta Americana")

        habitacion1 = Habitacion(
            numeroHabitacion = 101,
            categoriaHabitacion = TipoHabitacion.DOBLE,
            tarifaNocturna = 1850.0
        )

        habitacion2 = Habitacion(
            numeroHabitacion = 201,
            categoriaHabitacion = TipoHabitacion.SUITE,
            tarifaNocturna = 3200.0
        )

        hotel.registrarHabitacion(habitacion1)
        hotel.registrarHabitacion(habitacion2)

        huesped1 = Huesped(
            nombreCompleto = "Carlos Mendoza Ríos",
            documentoIdentidad = "MERC850412HDF",
            correoElectronico = "carlos.mendoza@gmail.com",
            telefonoContacto = "+52 55 4821 3390"
        )

        huesped2 = Huesped(
            nombreCompleto = "Sofía Ramírez Castillo",
            documentoIdentidad = "RACS920718MDF",
            correoElectronico = "sofia.ramirez@outlook.com",
            telefonoContacto = "+52 33 9871 2245"
        )
    }

    @Test
    fun `test crear habitacion con datos correctos`() {
        assertEquals(101, habitacion1.numeroHabitacion)
        assertEquals(TipoHabitacion.DOBLE, habitacion1.categoriaHabitacion)
        assertEquals(1850.0, habitacion1.tarifaNocturna)
        assertTrue(habitacion1.estadoDisponibilidad)
    }

    @Test
    fun `test crear reservacion exitosa`() {
        val fechaEntrada = LocalDate.of(2026, 3, 10)
        val fechaSalida = LocalDate.of(2026, 3, 15)

        val resultado = hotel.crearReservacion(101, huesped1, fechaEntrada, fechaSalida)

        assertTrue(resultado.isSuccess)
        assertFalse(habitacion1.estadoDisponibilidad)
        assertEquals(1, huesped1.obtenerTotalReservaciones())
    }

    @Test
    fun `test verificar disponibilidad correctamente`() {
        val fechaEntrada = LocalDate.of(2026, 3, 10)
        val fechaSalida = LocalDate.of(2026, 3, 15)

        assertTrue(hotel.verificarDisponibilidad(101, fechaEntrada, fechaSalida))

        hotel.crearReservacion(101, huesped1, fechaEntrada, fechaSalida)

        assertFalse(hotel.verificarDisponibilidad(101, fechaEntrada, fechaSalida))
    }

    @Test
    fun `test calcular costo total de reservacion`() {
        val fechaEntrada = LocalDate.of(2026, 3, 10)
        val fechaSalida = LocalDate.of(2026, 3, 14) // 4 noches

        val resultado = hotel.crearReservacion(101, huesped1, fechaEntrada, fechaSalida)
        val reservacion = resultado.getOrNull()!!

        assertEquals(4L, reservacion.calcularNochesEstadia())

        // 4 noches * $1850 * 1.5 (multiplicador DOBLE) = $11,100
        val costoEsperado = 4 * 1850.0 * 1.5
        assertEquals(costoEsperado, reservacion.calcularCostoTotal())
    }

    @Test
    fun `test cancelar reservacion libera habitacion`() {
        val fechaEntrada = LocalDate.of(2026, 3, 10)
        val fechaSalida = LocalDate.of(2026, 3, 14)

        val resultado = hotel.crearReservacion(101, huesped1, fechaEntrada, fechaSalida)
        val reservacion = resultado.getOrNull()!!

        assertFalse(habitacion1.estadoDisponibilidad)
        assertTrue(reservacion.activa)

        val cancelada = hotel.cancelarReservacion(reservacion)

        assertTrue(cancelada)
        assertTrue(habitacion1.estadoDisponibilidad)
        assertFalse(reservacion.activa)
    }

    @Test
    fun `test no permitir reservacion con fechas invalidas`() {
        val fechaEntrada = LocalDate.of(2026, 3, 15)
        val fechaSalida = LocalDate.of(2026, 3, 10)

        assertThrows(IllegalArgumentException::class.java) {
            Reservacion(habitacion1, huesped1, fechaEntrada, fechaSalida)
        }
    }

    @Test
    fun `test buscar habitaciones por categoria`() {
        val habitacionesSuite = hotel.buscarHabitacionesPorCategoria(TipoHabitacion.SUITE)

        assertEquals(1, habitacionesSuite.size)
        assertEquals(201, habitacionesSuite[0].numeroHabitacion)
    }

    @Test
    fun `test reservaciones solapadas no permitidas`() {
        val fecha1Entrada = LocalDate.of(2026, 3, 10)
        val fecha1Salida = LocalDate.of(2026, 3, 15)

        val fecha2Entrada = LocalDate.of(2026, 3, 13)
        val fecha2Salida = LocalDate.of(2026, 3, 18)

        val resultado1 = hotel.crearReservacion(101, huesped1, fecha1Entrada, fecha1Salida)
        assertTrue(resultado1.isSuccess)

        val resultado2 = hotel.crearReservacion(101, huesped2, fecha2Entrada, fecha2Salida)
        assertTrue(resultado2.isFailure)
    }

    @Test
    fun `test multiples huespedes en diferentes habitaciones`() {
        val fechaEntrada = LocalDate.of(2026, 4, 5)
        val fechaSalida = LocalDate.of(2026, 4, 10)

        val res1 = hotel.crearReservacion(101, huesped1, fechaEntrada, fechaSalida)
        val res2 = hotel.crearReservacion(201, huesped2, fechaEntrada, fechaSalida)

        assertTrue(res1.isSuccess)
        assertTrue(res2.isSuccess)
        assertEquals(2, hotel.consultarReservacionesActivas().size)
    }

    @Test
    fun `test historial de reservaciones del huesped`() {
        val primeraEstadia = LocalDate.of(2026, 3, 10)
        val segundaEstadia = LocalDate.of(2026, 5, 20)

        hotel.crearReservacion(101, huesped1, primeraEstadia, primeraEstadia.plusDays(3))
        hotel.crearReservacion(201, huesped1, segundaEstadia, segundaEstadia.plusDays(2))

        assertEquals(2, huesped1.obtenerTotalReservaciones())
    }

    @Test
    fun `test calcular ingresos proyectados del hotel`() {
        val fechaEntrada = LocalDate.of(2026, 4, 5)
        val fechaSalida = LocalDate.of(2026, 4, 10) // 5 noches

        hotel.crearReservacion(101, huesped1, fechaEntrada, fechaSalida)
        hotel.crearReservacion(201, huesped2, fechaEntrada, fechaSalida)

        // Habitacion 101: 5 * 1850 * 1.5 = 13,875
        // Habitacion 201: 5 * 3200 * 2.5 = 40,000
        // Total: 53,875
        val ingresosEsperados = (5 * 1850.0 * 1.5) + (5 * 3200.0 * 2.5)
        assertEquals(ingresosEsperados, hotel.calcularIngresosProyectados())
    }

    @Test
    fun `test calcular gasto total del huesped`() {
        val primeraEstadia = LocalDate.of(2026, 3, 10)
        val segundaEstadia = LocalDate.of(2026, 5, 20)

        hotel.crearReservacion(101, huesped1, primeraEstadia, primeraEstadia.plusDays(4))
        hotel.crearReservacion(201, huesped1, segundaEstadia, segundaEstadia.plusDays(3))

        // Estadia 1: 4 * 1850 * 1.5 = 11,100
        // Estadia 2: 3 * 3200 * 2.5 = 24,000
        // Total: 35,100
        val gastoEsperado = (4 * 1850.0 * 1.5) + (3 * 3200.0 * 2.5)
        assertEquals(gastoEsperado, huesped1.calcularGastoTotal())
    }
}