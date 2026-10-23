package ucb.edu.bo.places.data.seed

import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.core.sync.SEED_UPDATED_AT
import ucb.edu.bo.places.data.mapper.toEntity
import ucb.edu.bo.places.domain.model.CampusPlace

object PlacesSeed {
    val items = listOf(
        CampusPlace(1, "Tomar un café", "Cafetería", 15, Category.SOCIAL),
        CampusPlace(2, "Study Session", "Biblioteca", 25, Category.ESTUDIO),
        CampusPlace(3, "Caminata", "Jardines", 15, Category.ENERGIA),
        CampusPlace(4, "Tomar un café", "Cafetería", 15, Category.SOCIAL),
        CampusPlace(5, "Study Session", "Sala de estudio", 25, Category.ESTUDIO),
        CampusPlace(6, "Siesta corta", "Sala de descanso", 20, Category.RELAX),
        CampusPlace(7, "Leer en el patio", "Patio central", 20, Category.RELAX),
        CampusPlace(8, "Caminata", "Jardines", 15, Category.ENERGIA),
    )

    val entities = items.map { it.toEntity(SEED_UPDATED_AT) }
}
