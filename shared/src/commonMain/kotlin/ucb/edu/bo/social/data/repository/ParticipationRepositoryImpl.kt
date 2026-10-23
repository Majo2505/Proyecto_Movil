package ucb.edu.bo.social.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.withTimeoutOrNull
import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.social.data.datasource.ActivityLiveDataSource
import ucb.edu.bo.social.domain.model.LiveParticipants
import ucb.edu.bo.social.domain.model.participantKey
import ucb.edu.bo.social.domain.repository.ParticipationRepository

class ParticipationRepositoryImpl(private val dataSource: ActivityLiveDataSource) : ParticipationRepository {

    override fun observe(): Flow<LiveParticipants> = dataSource.observe().catch { }

    override suspend fun join(activityId: Int, userId: String): Result<Unit> = safeCall {
        withTimeoutOrNull(WRITE_TIMEOUT_MS) { dataSource.join(activityId, participantKey(userId)) }
        Unit
    }

    override suspend fun leave(activityId: Int, userId: String): Result<Unit> = safeCall {
        withTimeoutOrNull(WRITE_TIMEOUT_MS) { dataSource.leave(activityId, participantKey(userId)) }
        Unit
    }

    private companion object {
        const val WRITE_TIMEOUT_MS = 5_000L
    }
}
