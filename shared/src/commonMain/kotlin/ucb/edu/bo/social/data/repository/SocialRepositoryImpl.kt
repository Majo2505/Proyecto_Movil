package ucb.edu.bo.social.data.repository

import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.core.sync.SyncEngine
import ucb.edu.bo.core.sync.currentTimeMillis
import ucb.edu.bo.social.data.entity.ActivityEntity
import ucb.edu.bo.social.data.mapper.toModel
import ucb.edu.bo.social.data.seed.ActivitiesSeed
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.repository.SocialRepository

class SocialRepositoryImpl(
    local: LocalStore<ActivityEntity>,
    remote: RemoteStore<ActivityEntity>,
    private val now: () -> Long = ::currentTimeMillis,
) : SocialRepository {

    private val engine = SyncEngine(
        local = local,
        remote = remote,
        seed = ActivitiesSeed.entities,
        mergeRemote = { localItem, remoteItem -> remoteItem.copy(joined = localItem?.joined ?: false) },
    )

    override suspend fun getActivities(): Result<List<SocialActivity>> =
        safeCall { engine.readAll().map { it.toModel() } }

    override suspend fun join(activityId: Int): Result<List<SocialActivity>> = safeCall {
        val target = engine.readAll().firstOrNull { it.id == activityId }
        if (target != null && !target.joined) {
            engine.write(target.copy(people = target.people + 1, joined = true, updatedAt = now()))
        }
        engine.readAll().map { it.toModel() }
    }

    override suspend fun sync(): Result<Unit> = engine.sync()
}
