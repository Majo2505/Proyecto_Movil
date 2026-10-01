package ucb.edu.bo.places.domain.usecase

import ucb.edu.bo.places.domain.model.CampusPlace
import ucb.edu.bo.places.domain.repository.PlacesRepository

class GetPlacesUseCase(private val repository: PlacesRepository) {
    suspend operator fun invoke(): List<CampusPlace> = repository.getPlaces()
}
