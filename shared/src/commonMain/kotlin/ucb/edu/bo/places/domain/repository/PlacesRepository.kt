package ucb.edu.bo.places.domain.repository

import ucb.edu.bo.places.domain.model.CampusPlace

interface PlacesRepository {
    suspend fun getPlaces(): List<CampusPlace>
}
