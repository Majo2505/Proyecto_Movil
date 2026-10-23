package ucb.edu.bo.places.domain.repository

import ucb.edu.bo.places.domain.model.CampusPlace

interface PlacesRepository {
    suspend fun getPlaces(): Result<List<CampusPlace>>

    suspend fun sync(): Result<Unit>
}