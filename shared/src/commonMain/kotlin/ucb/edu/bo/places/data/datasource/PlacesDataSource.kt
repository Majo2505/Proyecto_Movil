package ucb.edu.bo.places.data.datasource

import ucb.edu.bo.core.designsystem.Category
import ucb.edu.bo.places.domain.model.CampusPlace

interface PlacesDataSource {
    suspend fun getPlaces(): List<CampusPlace>
}

/** Datos en memoria; se reemplaza por Ktor/backend sin tocar domain ni presentation. */
class MockPlacesDataSource : PlacesDataSource {
    override suspend fun getPlaces() = listOf(
        CampusPlace(1, "Tomar un café", "Cafetería", 15, Category.SOCIAL),
        CampusPlace(2, "Study Session", "Biblioteca", 25, Category.ESTUDIO),
        CampusPlace(3, "Caminata", "Jardines", 15, Category.ENERGIA),
        CampusPlace(4, "Tomar un café", "Cafetería", 15, Category.SOCIAL),
        CampusPlace(5, "Study Session", "Sala de estudio", 25, Category.ESTUDIO),
        CampusPlace(6, "Siesta corta", "Sala de descanso", 20, Category.RELAX),
        CampusPlace(7, "Leer en el patio", "Patio central", 20, Category.RELAX),
        CampusPlace(8, "Caminata", "Jardines", 15, Category.ENERGIA),
    )
}
