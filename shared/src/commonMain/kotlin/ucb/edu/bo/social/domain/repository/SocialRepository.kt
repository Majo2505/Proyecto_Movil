package ucb.edu.bo.social.domain.repository

import ucb.edu.bo.social.domain.model.SocialActivity

interface SocialRepository {
    suspend fun getActivities(): Result<List<SocialActivity>>

    /** Suma una persona a la actividad y devuelve la lista actualizada. */
    suspend fun join(activityId: Int): Result<List<SocialActivity>>

    suspend fun sync(): Result<Unit>
}