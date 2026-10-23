package ucb.edu.bo.social.domain.usecase

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.social.domain.model.LiveParticipants
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.repository.ParticipationRepository
import ucb.edu.bo.social.domain.repository.SocialRepository

class GetSocialActivitiesUseCase(private val repository: SocialRepository) {
    suspend operator fun invoke(): Result<List<SocialActivity>> = repository.getActivities()
}

class ObserveActivityParticipantsUseCase(private val repository: ParticipationRepository) {
    operator fun invoke(): Flow<LiveParticipants> = repository.observe()
}

class JoinActivityUseCase(private val repository: ParticipationRepository) {
    suspend operator fun invoke(activityId: Int, userId: String): Result<Unit> = repository.join(activityId, userId)
}

class LeaveActivityUseCase(private val repository: ParticipationRepository) {
    suspend operator fun invoke(activityId: Int, userId: String): Result<Unit> = repository.leave(activityId, userId)
}
