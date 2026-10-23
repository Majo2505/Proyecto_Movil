package ucb.edu.bo.discover.data.seed

import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.core.sync.SEED_UPDATED_AT
import ucb.edu.bo.discover.data.mapper.toEntity
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent

object EventsSeed {
    val items = listOf(
        UniversityEvent(1, "Exposición de fotografía", "14:00 - 16:00", "Hall de la Universidad", Category.RELAX, EventTab.HOY),
        UniversityEvent(2, "Partido de voleibol UCB vs UPB", "17:00", "Canchas Tapuraya 1", Category.SOCIAL, EventTab.HOY),
        UniversityEvent(3, "Feria de emprendimientos", "08:00 - 14:00", "Hall de la Universidad", Category.ENERGIA, EventTab.HOY),
        UniversityEvent(4, "Charla de innovación", "Miércoles 10:00", "Auditorio", Category.ESTUDIO, EventTab.ESTA_SEMANA),
        UniversityEvent(5, "Torneo de ajedrez", "Jueves 15:00", "Sala de juegos", Category.SOCIAL, EventTab.ESTA_SEMANA),
        UniversityEvent(6, "Club de lectura", "Martes 12:30", "Biblioteca", Category.RELAX, EventTab.CLUBS),
        UniversityEvent(7, "Club de robótica", "Viernes 16:00", "Laboratorio 2", Category.ESTUDIO, EventTab.CLUBS),
    )

    val entities = items.map { it.toEntity(SEED_UPDATED_AT) }
}
