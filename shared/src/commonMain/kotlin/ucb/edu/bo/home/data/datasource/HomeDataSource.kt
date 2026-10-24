package ucb.edu.bo.home.data.datasource

import ucb.edu.bo.home.domain.model.Gap
import ucb.edu.bo.home.domain.model.HomeSuggestion
import ucb.edu.bo.suggestions.data.seed.SuggestionsSeed

interface HomeDataSource {
    suspend fun getCurrentGap(): Gap

    suspend fun getSuggestions(): List<HomeSuggestion>
}

/** Datos en memoria; reutiliza las actividades de SuggestionsSeed sin alterar domain ni presentation. */
class MockHomeDataSource : HomeDataSource {
    override suspend fun getCurrentGap() = Gap(
        freeMinutes = 45,
        nextClass = "Álgebra Lineal",
        nextClassTime = "19:00",
        progress = 0.5f,
    )

    override suspend fun getSuggestions(): List<HomeSuggestion> = SuggestionsSeed.items.map { item ->
        HomeSuggestion(
            id = item.id,
            title = item.title,
            place = item.place,
            minutes = item.minutes,
            category = item.category,
        )
    }
}
