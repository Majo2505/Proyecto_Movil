package ucb.edu.bo.home.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.DsThemeMode
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.usecase.PrioritizeSuggestionsUseCase

private val previewSuggestions = listOf(
    Suggestion(1, "Deep Work", "Concentración sin distracciones", "Biblioteca", 25, Category.ESTUDIO),
    Suggestion(2, "Repaso rápido", "Repasa apuntes", "Sala de estudio", 15, Category.ESTUDIO),
    Suggestion(3, "Caminata breve", "Paseo corto", "Jardín Bloque B", 25, Category.RELAX),
    Suggestion(4, "Respiración guiada", "Minutos de calma", "Jardines", 10, Category.RELAX),
    Suggestion(5, "Tomar un café", "Charla con compañeros", "Cafetería", 15, Category.SOCIAL),
    Suggestion(6, "Partido improvisado", "Pichanga en la cancha", "Cancha", 30, Category.SOCIAL),
    Suggestion(7, "Estiramientos", "Activa el cuerpo", "Patio central", 10, Category.ENERGIA),
    Suggestion(8, "Trote suave", "Vuelta rápida al campus", "Pista", 25, Category.ENERGIA),
)

private val prioritizeUseCase = PrioritizeSuggestionsUseCase()

@Preview
@Composable
fun HomeScreenPreviewSinMood() {
    BreakUTheme {
        HomeContent(
            state = HomeState(
                suggestions = previewSuggestions,
                currentMood = null,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun HomeScreenPreviewMoodCansado() {
    BreakUTheme {
        HomeContent(
            state = HomeState(
                suggestions = prioritizeUseCase(previewSuggestions, Mood.CANSADO),
                currentMood = Mood.CANSADO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun HomeScreenPreviewMoodEnfocado() {
    BreakUTheme {
        HomeContent(
            state = HomeState(
                suggestions = prioritizeUseCase(previewSuggestions, Mood.ENFOCADO),
                currentMood = Mood.ENFOCADO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun HomeScreenPreviewMoodEnergetico() {
    BreakUTheme {
        HomeContent(
            state = HomeState(
                suggestions = prioritizeUseCase(previewSuggestions, Mood.ENERGETICO),
                currentMood = Mood.ENERGETICO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun HomeScreenPreviewMoodSocial() {
    BreakUTheme {
        HomeContent(
            state = HomeState(
                suggestions = prioritizeUseCase(previewSuggestions, Mood.SOCIAL),
                currentMood = Mood.SOCIAL,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun HomeScreenPreviewTemaOscuro() {
    BreakUTheme(mode = DsThemeMode.DARK) {
        HomeContent(
            state = HomeState(
                suggestions = prioritizeUseCase(previewSuggestions, Mood.CANSADO),
                currentMood = Mood.CANSADO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun HomeScreenPreviewAltoContraste() {
    BreakUTheme(mode = DsThemeMode.HIGH_CONTRAST) {
        HomeContent(
            state = HomeState(
                suggestions = prioritizeUseCase(previewSuggestions, Mood.ENFOCADO),
                currentMood = Mood.ENFOCADO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 320)
@Composable
fun HomeScreenPreviewAncho320dp() {
    BreakUTheme {
        HomeContent(
            state = HomeState(
                suggestions = prioritizeUseCase(previewSuggestions, Mood.ENERGETICO),
                currentMood = Mood.ENERGETICO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview(fontScale = 1.5f)
@Composable
fun HomeScreenPreviewFuente150() {
    BreakUTheme {
        HomeContent(
            state = HomeState(
                suggestions = prioritizeUseCase(previewSuggestions, Mood.SOCIAL),
                currentMood = Mood.SOCIAL,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}
