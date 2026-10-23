package ucb.edu.bo.social.data.datasource

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.database
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ucb.edu.bo.social.domain.model.LiveParticipants

class ActivityLiveDatabase : ActivityLiveDataSource {
    private val root by lazy { Firebase.database.reference("activities_live") }

    override fun observe(): Flow<LiveParticipants> = root.valueEvents.map { snapshot ->
        snapshot.children.mapNotNull { activity ->
            val id = activity.key?.toIntOrNull() ?: return@mapNotNull null
            id to activity.child("participants").children.mapNotNull { it.key }.toSet()
        }.toMap()
    }

    override suspend fun join(activityId: Int, participantKey: String) {
        root.child("$activityId/participants/$participantKey").setValue(true)
    }

    override suspend fun leave(activityId: Int, participantKey: String) {
        root.child("$activityId/participants/$participantKey").removeValue()
    }
}
