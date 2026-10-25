package ucb.edu.bo.schedule.domain.model

object SampleSchedule {
    val items = listOf(
        lesson("Cálculo II", "A1-2", 1, "07:30", "09:00"),
        lesson("Programación Móvil", "Lab 3", 1, "11:00", "12:30"),
        lesson("Física II", "B2-1", 1, "15:00", "16:30"),
        lesson("Álgebra Lineal", "A1-4", 1, "19:00", "20:30"),
        lesson("Base de Datos II", "Lab 1", 2, "08:00", "09:30"),
        lesson("Inglés Técnico", "C1-3", 2, "10:30", "12:00"),
        lesson("Estadística", "A2-1", 2, "16:00", "17:30"),
        lesson("Cálculo II", "A1-2", 3, "07:30", "09:00"),
        lesson("Programación Móvil", "Lab 3", 3, "11:00", "12:30"),
        lesson("Ética Profesional", "B1-2", 3, "18:00", "19:30"),
        lesson("Base de Datos II", "Lab 1", 4, "08:00", "09:30"),
        lesson("Redes I", "Lab 2", 4, "14:00", "15:30"),
        lesson("Álgebra Lineal", "A1-4", 4, "19:00", "20:30"),
        lesson("Física II", "B2-1", 5, "09:00", "10:30"),
        lesson("Taller de Proyectos", "Auditorio", 5, "15:00", "17:00"),
        lesson("Club de robótica", "Laboratorio 2", 6, "09:00", "11:00"),
    )

    private fun lesson(name: String, room: String, day: Int, start: String, end: String) = ClassSession(
        id = 0,
        name = name,
        room = room,
        dayOfWeek = day,
        startMinute = requireNotNull(parseTime(start)),
        endMinute = requireNotNull(parseTime(end)),
    )
}
