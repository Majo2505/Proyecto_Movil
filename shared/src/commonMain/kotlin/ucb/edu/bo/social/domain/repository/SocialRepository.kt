package ucb.edu.bo.social.domain.repository

import ucb.edu.bo.social.domain.model.SocialActivity

interface SocialRepository {
    suspend fun getActivities(): Result<List<SocialActivity>>

    suspend fun create(activity: SocialActivity): Result<SocialActivity>

    suspend fun sync(): Result<Unit>
}
