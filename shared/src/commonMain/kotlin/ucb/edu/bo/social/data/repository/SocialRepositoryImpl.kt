package ucb.edu.bo.social.data.repository

import ucb.edu.bo.social.data.datasource.SocialDataSource
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.repository.SocialRepository

class SocialRepositoryImpl(private val dataSource: SocialDataSource) : SocialRepository {
    override suspend fun getActivities(): List<SocialActivity> = dataSource.getActivities()

    override suspend fun join(activityId: Int): List<SocialActivity> = dataSource.join(activityId)
}
