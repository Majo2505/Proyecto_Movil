package ucb.edu.bo.social.data.datasource

import ucb.edu.bo.core.designsystem.Category
import ucb.edu.bo.social.domain.model.SocialActivity

interface SocialDataSource {
    suspend fun getActivities(): List<SocialActivity>

    suspend fun join(activityId: Int): List<SocialActivity>
}

/** Datos en memoria; se reemplaza por Ktor/backend sin tocar domain ni presentation. */
class MockSocialDataSource : SocialDataSource {
    private var activities = listOf(
        SocialActivity(1, "Tutorías de física", "Resolución de ejercicios en grupo", "A1-4", 30, 5, Category.ESTUDIO),
        SocialActivity(2, "Partido de básquetbol", "Partido amistoso, todos son bienvenidos", "Cancha", 25, 3, Category.SOCIAL),
    )

    override suspend fun getActivities() = activities

    override suspend fun join(activityId: Int): List<SocialActivity> {
        activities = activities.map {
            if (it.id == activityId && !it.joined) it.copy(people = it.people + 1, joined = true) else it
        }
        return activities
    }
}
