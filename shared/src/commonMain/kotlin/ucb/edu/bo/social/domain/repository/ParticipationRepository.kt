package ucb.edu.bo.social.domain.repository

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.social.domain.model.LiveParticipants

interface ParticipationRepository {
    fun observe(): Flow<LiveParticipants>

    suspend fun join(activityId: Int, userId: String): Result<Unit>

    suspend fun leave(activityId: Int, userId: String): Result<Unit>
}
