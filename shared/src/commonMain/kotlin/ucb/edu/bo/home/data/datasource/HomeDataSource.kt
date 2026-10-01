package ucb.edu.bo.home.data.datasource

import ucb.edu.bo.core.designsystem.Category
import ucb.edu.bo.home.domain.model.Gap
import ucb.edu.bo.home.domain.model.HomeSuggestion

interface HomeDataSource {
    suspend fun getCurrentGap(): Gap

    suspend fun getSuggestions(): List<HomeSuggestion>
}

/** Datos en memoria; se reemplaza por Ktor/backend sin tocar domain ni presentation. */
class MockHomeDataSource : HomeDataSource {
    override suspend fun getCurrentGap() = Gap(
        freeMinutes = 45,
        nextClass = "Álgebra Lineal",
        nextClassTime = "19:00",
        progress = 0.5f,
    )

    override suspend fun getSuggestions() = listOf(
        HomeSuggestion(1, "Tomar un café", "Cafetería", 15, Category.SOCIAL),
        HomeSuggestion(2, "Study Session", "Biblioteca", 25, Category.ESTUDIO),
        HomeSuggestion(3, "Caminata", "Jardines", 15, Category.ENERGIA),
    )
}
