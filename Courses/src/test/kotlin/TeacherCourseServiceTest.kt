

import course.Course
import course.CourseRepository
import course.InMemoryCourseRepository
import course.InMemoryTeacherRepository
import course.Student
import course.Teacher
import course.TeacherCourseService
import course.TeacherRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows

class TeacherCourseServiceTest {

    private lateinit var courseRepository: CourseRepository
    private lateinit var teacherRepository: TeacherRepository
    private lateinit var teacherCourseService: TeacherCourseService

    @BeforeEach
    fun setUp() {
        courseRepository = InMemoryCourseRepository()
        teacherRepository = InMemoryTeacherRepository()
        teacherCourseService = TeacherCourseService(courseRepository, teacherRepository)
    }

    @Test
    fun `assign teacher to course successfully`() {
        // Arrange
        val teacher = Teacher("T001", "Dr. García", "Matemáticas")
        val course = Course("MATH101", "Matemáticas Básicas", 30)

        teacherRepository.add(teacher)
        courseRepository.add(course)

        // Act
        teacherCourseService.setTeacherToCourse("T001", "MATH101")

        // Assert
        assertEquals(teacher, course.getTeacher())
    }

    @Test
    fun `assign teacher throws exception when teacher not found`() {
        // Arrange
        val course = Course("MATH101", "Matemáticas Básicas", 30)
        courseRepository.add(course)

        // Act & Assert
        val exception = assertThrows<IllegalArgumentException> {
            teacherCourseService.setTeacherToCourse("T999", "MATH101")
        }
        assertEquals("Teacher T999 not exist", exception.message)
    }

    @Test
    fun `assign teacher throws exception when course not found`() {
        // Arrange
        val teacher = Teacher("T001", "Dr. García", "Matemáticas")
        teacherRepository.add(teacher)

        // Act & Assert
        val exception = assertThrows<IllegalArgumentException> {
            teacherCourseService.setTeacherToCourse("T001", "INVALID")
        }
        assertEquals("Course INVALID not exist", exception.message)
    }

    @Test
    fun `assign teacher throws exception when both teacher and course not found`() {
        // Act & Assert - El teacher se busca primero
        val exception = assertThrows<IllegalArgumentException> {
            teacherCourseService.setTeacherToCourse("T999", "INVALID")
        }
        assertEquals("Teacher T999 not exist", exception.message)
    }

    @Test
    fun `reassign different teacher to same course`() {
        // Arrange
        val teacher1 = Teacher("T001", "Dr. García", "Matemáticas")
        val teacher2 = Teacher("T002", "Dr. Rodríguez", "Matemáticas")
        val course = Course("MATH101", "Matemáticas Básicas", 30)

        teacherRepository.add(teacher1)
        teacherRepository.add(teacher2)
        courseRepository.add(course)

        // Act - Asignar primer profesor
        teacherCourseService.setTeacherToCourse("T001", "MATH101")
        assertEquals(teacher1, course.getTeacher())

        // Act - Reasignar segundo profesor
        teacherCourseService.setTeacherToCourse("T002", "MATH101")

        // Assert - El segundo profesor debe reemplazar al primero
        assertEquals(teacher2, course.getTeacher())
    }

    @Test
    fun `assign same teacher to multiple courses`() {
        // Arrange
        val teacher = Teacher("T001", "Dr. García", "Matemáticas")
        val course1 = Course("MATH101", "Matemáticas Básicas", 30)
        val course2 = Course("MATH201", "Cálculo I", 30)
        val course3 = Course("MATH301", "Álgebra Lineal", 30)

        teacherRepository.add(teacher)
        courseRepository.add(course1)
        courseRepository.add(course2)
        courseRepository.add(course3)

        // Act
        teacherCourseService.setTeacherToCourse("T001", "MATH101")
        teacherCourseService.setTeacherToCourse("T001", "MATH201")
        teacherCourseService.setTeacherToCourse("T001", "MATH301")

        // Assert
        assertEquals(teacher, course1.getTeacher())
        assertEquals(teacher, course2.getTeacher())
        assertEquals(teacher, course3.getTeacher())
    }

    @Test
    fun `course initially has no teacher`() {
        // Arrange
        val course = Course("MATH101", "Matemáticas Básicas", 30)
        courseRepository.add(course)

        // Assert
        assertNull(course.getTeacher())
    }

    @Test
    fun `verify teacher properties after assignment`() {
        // Arrange
        val teacher = Teacher("T001", "Dr. Ana García", "Matemáticas Avanzadas")
        val course = Course("MATH101", "Matemáticas Básicas", 30)

        teacherRepository.add(teacher)
        courseRepository.add(course)

        // Act
        teacherCourseService.setTeacherToCourse("T001", "MATH101")

        // Assert
        val assignedTeacher = course.getTeacher()
        assertNotNull(assignedTeacher)
        assertEquals("T001", assignedTeacher?.id)
        assertEquals("Dr. Ana García", assignedTeacher?.name)
        assertEquals("Matemáticas Avanzadas", assignedTeacher?.speciality)
    }

    @Test
    fun `assign different teachers to different courses`() {
        // Arrange
        val teacherMath = Teacher("T001", "Dr. García", "Matemáticas")
        val teacherPhysics = Teacher("T002", "Dr. López", "Física")
        val teacherChem = Teacher("T003", "Dr. Martínez", "Química")

        val courseMath = Course("MATH101", "Matemáticas Básicas", 30)
        val coursePhysics = Course("PHYS101", "Física I", 30)
        val courseChem = Course("CHEM101", "Química General", 30)

        teacherRepository.add(teacherMath)
        teacherRepository.add(teacherPhysics)
        teacherRepository.add(teacherChem)

        courseRepository.add(courseMath)
        courseRepository.add(coursePhysics)
        courseRepository.add(courseChem)

        // Act
        teacherCourseService.setTeacherToCourse("T001", "MATH101")
        teacherCourseService.setTeacherToCourse("T002", "PHYS101")
        teacherCourseService.setTeacherToCourse("T003", "CHEM101")

        // Assert
        assertEquals(teacherMath, courseMath.getTeacher())
        assertEquals(teacherPhysics, coursePhysics.getTeacher())
        assertEquals(teacherChem, courseChem.getTeacher())
    }

    @Test
    fun `teacher data class equality and properties`() {
        // Arrange & Act
        val teacher1 = Teacher("T001", "Dr. García", "Matemáticas")
        val teacher2 = Teacher("T001", "Dr. García", "Matemáticas")
        val teacher3 = Teacher("T002", "Dr. García", "Matemáticas")

        // Assert - Data class equality
        assertEquals(teacher1, teacher2)
        assertNotEquals(teacher1, teacher3)

        // Assert - Properties
        assertEquals("T001", teacher1.id)
        assertEquals("Dr. García", teacher1.name)
        assertEquals("Matemáticas", teacher1.speciality)
    }

    @Test
    fun `integration test - complete workflow`() {
        // Arrange
        val teacher = Teacher("T001", "Dr. García", "Matemáticas")
        val course = Course("MATH101", "Matemáticas Básicas", 30)
        val student = Student("S001", "Juan Pérez")

        teacherRepository.add(teacher)
        courseRepository.add(course)

        // Act
        teacherCourseService.setTeacherToCourse("T001", "MATH101")
        course.enrollStudent(student)

        // Assert
        assertEquals(teacher, course.getTeacher())
        assertTrue(course.getStudents().contains(student))
        assertEquals("Dr. García", course.getTeacher()?.name)
    }
}