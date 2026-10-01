package ucb.edu.bo.places.data.repository

import ucb.edu.bo.places.data.datasource.PlacesDataSource
import ucb.edu.bo.places.domain.model.CampusPlace
import ucb.edu.bo.places.domain.repository.PlacesRepository

class PlacesRepositoryImpl(private val dataSource: PlacesDataSource) : PlacesRepository {
    override suspend fun getPlaces(): List<CampusPlace> = dataSource.getPlaces()
}
