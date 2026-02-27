import course.Course
import course.CourseRepository
import course.EnrollmentService
import course.InMemoryCourseRepository
import course.InMemoryStudentRepository
import course.Student
import course.StudentRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class EnrollmentServiceTest {

    private lateinit var courseRepository: CourseRepository
    private lateinit var studentRepository: StudentRepository
    private lateinit var enrollmentService: EnrollmentService

    @BeforeEach
    fun setUp() {
        courseRepository = InMemoryCourseRepository()
        studentRepository = InMemoryStudentRepository()
        enrollmentService = EnrollmentService(courseRepository, studentRepository)
    }

    @Test
    fun `enroll student successfully`() {
        // Arrange
        val student = Student("S001", "Juan Pérez")
        val course = Course("MATH101", "Matemáticas Básicas", 30)

        studentRepository.add(student)
        courseRepository.add(course)

        // Act
        enrollmentService.enroll("S001", "MATH101")

        // Assert
        assertTrue(course.getStudents().contains(student))
        assertTrue(student.getCourses().contains(course))
    }

    @Test
    fun `enroll throws exception when student not found`() {
        // Arrange
        val course = Course("MATH101", "Matemáticas Básicas", 30)
        courseRepository.add(course)

        // Act & Assert
        val exception = assertThrows<IllegalArgumentException> {
            enrollmentService.enroll("S999", "MATH101")
        }
        assertEquals("Student not found", exception.message)
    }

    @Test
    fun `enroll throws exception when course not found`() {
        // Arrange
        val student = Student("S001", "Juan Pérez")
        studentRepository.add(student)

        // Act & Assert
        val exception = assertThrows<IllegalArgumentException> {
            enrollmentService.enroll("S001", "INVALID")
        }
        assertEquals("Course not found", exception.message)
    }

    @Test
    fun `enroll throws exception when student already enrolled`() {
        // Arrange
        val student = Student("S001", "Juan Pérez")
        val course = Course("MATH101", "Matemáticas Básicas", 30)

        studentRepository.add(student)
        courseRepository.add(course)

        // Inscribir una vez
        enrollmentService.enroll("S001", "MATH101")

        // Act & Assert - Intentar inscribir de nuevo
        val exception = assertThrows<IllegalStateException> {
            enrollmentService.enroll("S001", "MATH101")
        }
        assertEquals("Enrollment failed: duplicated or full course", exception.message)
    }

    @Test
    fun `enroll throws exception when course is full`() {
        // Arrange
        val course = Course("MATH101", "Matemáticas Básicas", 2) // Capacidad de solo 2
        courseRepository.add(course)

        // Llenar el curso
        val student1 = Student("S001", "Estudiante 1")
        val student2 = Student("S002", "Estudiante 2")
        studentRepository.add(student1)
        studentRepository.add(student2)
        enrollmentService.enroll("S001", "MATH101")
        enrollmentService.enroll("S002", "MATH101")

        // Intentar agregar un tercero
        val student3 = Student("S003", "Estudiante 3")
        studentRepository.add(student3)

        // Act & Assert
        val exception = assertThrows<IllegalStateException> {
            enrollmentService.enroll("S003", "MATH101")
        }
        assertEquals("Enrollment failed: duplicated or full course", exception.message)
    }

    @Test
    fun `enroll multiple students in same course`() {
        // Arrange
        val course = Course("MATH101", "Matemáticas Básicas", 30)
        val student1 = Student("S001", "Juan Pérez")
        val student2 = Student("S002", "María García")
        val student3 = Student("S003", "Pedro López")

        courseRepository.add(course)
        studentRepository.add(student1)
        studentRepository.add(student2)
        studentRepository.add(student3)

        // Act
        enrollmentService.enroll("S001", "MATH101")
        enrollmentService.enroll("S002", "MATH101")
        enrollmentService.enroll("S003", "MATH101")

        // Assert
        assertEquals(3, course.getStudents().size)
        assertTrue(course.getStudents().containsAll(listOf(student1, student2, student3)))
    }

    @Test
    fun `enroll one student in multiple courses`() {
        // Arrange
        val student = Student("S001", "Juan Pérez")
        val course1 = Course("MATH101", "Matemáticas Básicas", 30)
        val course2 = Course("PHYS101", "Física I", 30)
        val course3 = Course("CHEM101", "Química General", 30)

        studentRepository.add(student)
        courseRepository.add(course1)
        courseRepository.add(course2)
        courseRepository.add(course3)

        // Act
        enrollmentService.enroll("S001", "MATH101")
        enrollmentService.enroll("S001", "PHYS101")
        enrollmentService.enroll("S001", "CHEM101")

        // Assert
        assertEquals(3, student.getCourses().size)
        assertTrue(student.getCourses().containsAll(listOf(course1, course2, course3)))
    }

    @Test
    fun `showCoursesByStudent displays correct output`() {
        // Arrange
        val student = Student("S001", "Juan Pérez")
        val course1 = Course("MATH101", "Matemáticas Básicas", 30)
        val course2 = Course("PHYS101", "Física I", 30)

        studentRepository.add(student)
        courseRepository.add(course1)
        courseRepository.add(course2)

        enrollmentService.enroll("S001", "MATH101")
        enrollmentService.enroll("S001", "PHYS101")

        // Capturar la salida de consola
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))

        // Act
        enrollmentService.showCoursesByStudent(student)

        // Assert
        val output = outputStream.toString()
        assertTrue(output.contains("📚 Cursos de Juan Pérez"))
        assertTrue(output.contains("- Matemáticas Básicas"))
        assertTrue(output.contains("- Física I"))

        // Restaurar System.out
        System.setOut(System.out)
    }

    @Test
    fun `showCoursesByStudent with no courses`() {
        // Arrange
        val student = Student("S001", "Juan Pérez")
        studentRepository.add(student)

        // Capturar la salida de consola
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))

        // Act
        enrollmentService.showCoursesByStudent(student)

        // Assert
        val output = outputStream.toString()
        assertTrue(output.contains("📚 Cursos de Juan Pérez"))
        assertFalse(output.contains("- "))

        // Restaurar System.out
        System.setOut(System.out)
    }

    @Test
    fun `showStudentsByCourse displays correct output`() {
        // Arrange
        val course = Course("MATH101", "Matemáticas Básicas", 30)
        val student1 = Student("S001", "Juan Pérez")
        val student2 = Student("S002", "María García")

        courseRepository.add(course)
        studentRepository.add(student1)
        studentRepository.add(student2)

        enrollmentService.enroll("S001", "MATH101")
        enrollmentService.enroll("S002", "MATH101")

        // Capturar la salida de consola
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))

        // Act
        enrollmentService.showStudentsByCourse(course)

        // Assert
        val output = outputStream.toString()
        assertTrue(output.contains("📘 Curso: Matemáticas Básicas"))
        assertTrue(output.contains("- Juan Pérez"))
        assertTrue(output.contains("- María García"))

        // Restaurar System.out
        System.setOut(System.out)
    }

    @Test
    fun `showStudentsByCourse with no students`() {
        // Arrange
        val course = Course("MATH101", "Matemáticas Básicas", 30)
        courseRepository.add(course)

        // Capturar la salida de consola
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))

        // Act
        enrollmentService.showStudentsByCourse(course)

        // Assert
        val output = outputStream.toString()
        assertTrue(output.contains("📘 Curso: Matemáticas Básicas"))
        assertFalse(output.contains("- "))

        // Restaurar System.out
        System.setOut(System.out)
    }
}