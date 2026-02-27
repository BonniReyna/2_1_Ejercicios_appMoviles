package course

interface TeacherRepository {
    fun add(teacher: Teacher)
    fun getById(id: String): Teacher?
}