package ucb.edu.bo.social.data.seed

import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.core.sync.SEED_UPDATED_AT
import ucb.edu.bo.social.data.mapper.toEntity
import ucb.edu.bo.social.domain.model.SocialActivity

object ActivitiesSeed {
    val items = listOf(
        SocialActivity(1, "Tutorías de física", "Resolución de ejercicios en grupo", "A1-4", 30, 5, Category.ESTUDIO),
        SocialActivity(2, "Partido de básquetbol", "Partido amistoso, todos son bienvenidos", "Cancha", 25, 3, Category.SOCIAL),
    )

    val entities = items.map { it.toEntity(SEED_UPDATED_AT) }
}
