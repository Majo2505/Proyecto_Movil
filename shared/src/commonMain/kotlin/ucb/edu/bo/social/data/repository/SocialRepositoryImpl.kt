package ucb.edu.bo.social.data.repository

import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.social.data.datasource.SocialDataSource
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.repository.SocialRepository

class SocialRepositoryImpl(private val dataSource: SocialDataSource) : SocialRepository {
    override suspend fun getActivities(): Result<List<SocialActivity>> =
        safeCall { dataSource.getActivities() }

    override suspend fun join(activityId: Int): Result<List<SocialActivity>> =
        safeCall { dataSource.join(activityId) }
}