package ucb.edu.bo.social.data.repository

import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.core.sync.SyncEngine
import ucb.edu.bo.social.data.entity.ActivityEntity
import ucb.edu.bo.social.data.mapper.toModel
import ucb.edu.bo.social.data.seed.ActivitiesSeed
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.repository.SocialRepository

class SocialRepositoryImpl(
    local: LocalStore<ActivityEntity>,
    remote: RemoteStore<ActivityEntity>,
) : SocialRepository {

    private val engine = SyncEngine(
        local = local,
        remote = remote,
        seed = ActivitiesSeed.entities,
        mergeRemote = { localItem, remoteItem -> remoteItem.copy(joined = localItem?.joined ?: false) },
    )

    override suspend fun getActivities(): Result<List<SocialActivity>> =
        safeCall { engine.readAll().map { it.toModel() } }

    override suspend fun sync(): Result<Unit> = engine.sync()
}
