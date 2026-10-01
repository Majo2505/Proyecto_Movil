package ucb.edu.bo.suggestions.data.datasource

import ucb.edu.bo.core.designsystem.Category
import ucb.edu.bo.suggestions.domain.model.Suggestion

interface SuggestionsDataSource {
    suspend fun getSuggestions(): List<Suggestion>
}

/** Datos en memoria; se reemplaza por Ktor/backend sin tocar domain ni presentation. */
class MockSuggestionsDataSource : SuggestionsDataSource {
    override suspend fun getSuggestions() = listOf(
        Suggestion(1, "Deep Work", "Sesión de concentración sin distracciones", "Biblioteca", 25, Category.ESTUDIO),
        Suggestion(2, "Repaso rápido", "Repasa tus apuntes de la próxima clase", "Sala de estudio", 15, Category.ESTUDIO),
        Suggestion(3, "Caminata breve", "Despeja la mente con un paseo corto", "Jardín Bloque B", 25, Category.RELAX),
        Suggestion(4, "Respiración guiada", "Unos minutos de calma antes de clase", "Jardines", 10, Category.RELAX),
        Suggestion(5, "Tomar un café", "Charla relajada con compañeros", "Cafetería", 15, Category.SOCIAL),
        Suggestion(6, "Partido improvisado", "Únete a una pichanga en la cancha", "Cancha", 30, Category.SOCIAL),
        Suggestion(7, "Estiramientos", "Activa el cuerpo después de estar sentado", "Patio central", 10, Category.ENERGIA),
        Suggestion(8, "Trote suave", "Una vuelta rápida al campus", "Pista", 25, Category.ENERGIA),
    )
}
