
package ucb.edu.bo.suggestions.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.DsThemeMode
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.suggestions.domain.model.Suggestion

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

@Preview
@Composable
fun SuggestionsScreenPreviewSinMood() {
    BreakUTheme {
        SuggestionsContent(
            state = SuggestionsState(
                all = previewSuggestions,
                currentMood = null,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun SuggestionsScreenPreviewConRecomendaciones() {
    BreakUTheme {
        SuggestionsContent(
            state = SuggestionsState(
                all = previewSuggestions,
                currentMood = Mood.CANSADO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun SuggestionsScreenPreviewConFiltrosActivos() {
    BreakUTheme {
        SuggestionsContent(
            state = SuggestionsState(
                all = previewSuggestions,
                category = Category.ESTUDIO,
                maxMinutes = 15,
                currentMood = Mood.CANSADO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun SuggestionsScreenPreviewSinCoincidencias() {
    BreakUTheme {
        SuggestionsContent(
            state = SuggestionsState(
                all = previewSuggestions.filter { it.category == Category.ESTUDIO },
                maxMinutes = 5,
                currentMood = Mood.CANSADO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun SuggestionsScreenPreviewTemaOscuro() {
    BreakUTheme(mode = DsThemeMode.DARK) {
        SuggestionsContent(
            state = SuggestionsState(
                all = previewSuggestions,
                currentMood = Mood.ENFOCADO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview
@Composable
fun SuggestionsScreenPreviewAltoContraste() {
    BreakUTheme(mode = DsThemeMode.HIGH_CONTRAST) {
        SuggestionsContent(
            state = SuggestionsState(
                all = previewSuggestions,
                currentMood = Mood.ENERGETICO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 320)
@Composable
fun SuggestionsScreenPreviewAncho320dp() {
    BreakUTheme {
        SuggestionsContent(
            state = SuggestionsState(
                all = previewSuggestions,
                currentMood = Mood.SOCIAL,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

@Preview(fontScale = 1.5f)
@Composable
fun SuggestionsScreenPreviewFuente150() {
    BreakUTheme {
        SuggestionsContent(
            state = SuggestionsState(
                all = previewSuggestions,
                currentMood = Mood.CANSADO,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}
