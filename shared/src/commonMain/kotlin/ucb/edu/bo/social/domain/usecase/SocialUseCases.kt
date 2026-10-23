package ucb.edu.bo.social.domain.usecase

import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.repository.SocialRepository

class GetSocialActivitiesUseCase(private val repository: SocialRepository) {
    suspend operator fun invoke(): Result<List<SocialActivity>> = repository.getActivities()
}

class JoinActivityUseCase(private val repository: SocialRepository) {
    suspend operator fun invoke(activityId: Int): Result<List<SocialActivity>> = repository.join(activityId)
}