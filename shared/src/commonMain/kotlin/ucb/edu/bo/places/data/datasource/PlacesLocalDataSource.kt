package ucb.edu.bo.places.data.datasource

import ucb.edu.bo.core.sync.LocalStore
import ucb.edu.bo.places.data.dao.PlaceDao
import ucb.edu.bo.places.data.entity.PlaceEntity

class PlacesLocalDataSource(private val dao: PlaceDao) : LocalStore<PlaceEntity> {
    override suspend fun getAll(): List<PlaceEntity> = dao.getAll()

    override suspend fun upsert(items: List<PlaceEntity>) = dao.upsertAll(items)
}
