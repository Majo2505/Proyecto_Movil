package ucb.edu.bo.social.domain.usecase

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.core.domain.Category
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

class CreateActivityUseCase(
    private val repository: SocialRepository,
    private val participation: ParticipationRepository,
) {
    suspend operator fun invoke(
        title: String,
        description: String,
        place: String,
        minutes: String,
        category: Category,
        userId: String,
    ): Result<SocialActivity> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("Escribe un título"))
        if (place.isBlank()) return Result.failure(IllegalArgumentException("Indica el lugar"))
        val duration = minutes.trim().toIntOrNull()
        if (duration == null || duration !in MIN_MINUTES..MAX_MINUTES) {
            return Result.failure(
                IllegalArgumentException("La duración debe estar entre $MIN_MINUTES y $MAX_MINUTES minutos"),
            )
        }
        val activity = SocialActivity(
            id = 0,
            title = title.trim(),
            description = description.trim(),
            place = place.trim(),
            minutes = duration,
            people = 0,
            category = category,
        )
        return repository.create(activity).onSuccess { created -> participation.join(created.id, userId) }
    }

    private companion object {
        const val MIN_MINUTES = 5
        const val MAX_MINUTES = 240
    }
}
