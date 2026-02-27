package course

class TeacherCourseService (
    private val courseRepository: CourseRepository,
    private val teacherRepository: TeacherRepository
) {
    fun setTeacherToCourse(id: String, courseCode: String) {
        val teacher = teacherRepository.getById(id)
            ?: throw IllegalArgumentException("Teacher $id not exist")

        val course = courseRepository.getByCode(courseCode)
            ?: throw IllegalArgumentException("Course $courseCode not exist")

        course.assignTeacher(teacher)
    }
}