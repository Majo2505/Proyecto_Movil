package ucb.edu.bo.places.data.repository

import ucb.edu.bo.core.domain.safeCall
import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.core.sync.RemoteStore
import ucb.edu.bo.core.sync.SyncEngine
import ucb.edu.bo.places.data.entity.PlaceEntity
import ucb.edu.bo.places.data.mapper.toModel
import ucb.edu.bo.places.data.seed.PlacesSeed
import ucb.edu.bo.places.domain.model.CampusPlace
import ucb.edu.bo.places.domain.repository.PlacesRepository

class PlacesRepositoryImpl(
    local: LocalStore<PlaceEntity>,
    remote: RemoteStore<PlaceEntity>,
) : PlacesRepository {

    private val engine = SyncEngine(local, remote, PlacesSeed.entities)

    override suspend fun getPlaces(): Result<List<CampusPlace>> =
        safeCall { engine.readAll().map { it.toModel() }.distinctBy { it.copy(id = 0) } }

    override suspend fun sync(): Result<Unit> = engine.sync()
}
