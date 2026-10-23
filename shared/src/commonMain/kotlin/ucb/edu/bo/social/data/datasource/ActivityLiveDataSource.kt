package ucb.edu.bo.social.data.datasource

import kotlinx.coroutines.flow.Flow
import ucb.edu.bo.social.domain.model.LiveParticipants

interface ActivityLiveDataSource {
    fun observe(): Flow<LiveParticipants>

    suspend fun join(activityId: Int, participantKey: String)

    suspend fun leave(activityId: Int, participantKey: String)
}
