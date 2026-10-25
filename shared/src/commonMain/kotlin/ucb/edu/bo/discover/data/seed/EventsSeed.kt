package ucb.edu.bo.discover.data.seed

import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.discover.data.mapper.toEntity
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent

const val EVENTS_SEED_UPDATED_AT = 2L

object EventsSeed {
    val items = listOf(
        UniversityEvent(
            1, "Exposición de fotografía", "14:00 - 16:00", "Hall de la Universidad", Category.RELAX, EventTab.HOY,
            "Muestra de fotografías de estudiantes sobre la vida en el campus. Entrada libre.",
            imageUrl(1),
        ),
        UniversityEvent(
            2, "Partido de voleibol UCB vs UPB", "17:00", "Canchas Tapuraya 1", Category.SOCIAL, EventTab.HOY,
            "Ven a alentar a la selección de la universidad en el clásico de voleibol.",
            imageUrl(2),
        ),
        UniversityEvent(
            3, "Feria de emprendimientos", "08:00 - 14:00", "Hall de la Universidad", Category.ENERGIA, EventTab.HOY,
            "Estudiantes presentan sus proyectos y emprendimientos. Habrá comida y premios.",
            imageUrl(3),
        ),
        UniversityEvent(
            4, "Charla de innovación", "Miércoles 10:00", "Auditorio", Category.ESTUDIO, EventTab.ESTA_SEMANA,
            "Profesionales de la industria cuentan cómo innovar desde la universidad.",
            imageUrl(4),
        ),
        UniversityEvent(
            5, "Torneo de ajedrez", "Jueves 15:00", "Sala de juegos", Category.SOCIAL, EventTab.ESTA_SEMANA,
            "Torneo relámpago abierto a todos los niveles. Inscripción en la sala de juegos.",
            imageUrl(5),
        ),
        UniversityEvent(
            6, "Club de lectura", "Martes 12:30", "Biblioteca", Category.RELAX, EventTab.CLUBS,
            "Cada semana comentamos un libro distinto. Trae tu almuerzo y tus ideas.",
            imageUrl(6),
        ),
        UniversityEvent(
            7, "Club de robótica", "Viernes 16:00", "Laboratorio 2", Category.ESTUDIO, EventTab.CLUBS,
            "Construimos y programamos robots para competencias nacionales.",
            imageUrl(7),
        ),
    )

    val entities = items.map { it.toEntity(EVENTS_SEED_UPDATED_AT) }

    private fun imageUrl(id: Int) = "https://picsum.photos/seed/breaku-evento-$id/800/450"
}
