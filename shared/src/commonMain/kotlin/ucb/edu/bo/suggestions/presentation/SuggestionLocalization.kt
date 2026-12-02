package ucb.edu.bo.suggestions.presentation

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.suggestions_activity_1_description
import proyecto.shared.generated.resources.suggestions_activity_1_place
import proyecto.shared.generated.resources.suggestions_activity_1_title
import proyecto.shared.generated.resources.suggestions_activity_2_description
import proyecto.shared.generated.resources.suggestions_activity_2_place
import proyecto.shared.generated.resources.suggestions_activity_2_title
import proyecto.shared.generated.resources.suggestions_activity_3_description
import proyecto.shared.generated.resources.suggestions_activity_3_place
import proyecto.shared.generated.resources.suggestions_activity_3_title
import proyecto.shared.generated.resources.suggestions_activity_4_description
import proyecto.shared.generated.resources.suggestions_activity_4_place
import proyecto.shared.generated.resources.suggestions_activity_4_title
import proyecto.shared.generated.resources.suggestions_activity_5_description
import proyecto.shared.generated.resources.suggestions_activity_5_place
import proyecto.shared.generated.resources.suggestions_activity_5_title
import proyecto.shared.generated.resources.suggestions_activity_6_description
import proyecto.shared.generated.resources.suggestions_activity_6_place
import proyecto.shared.generated.resources.suggestions_activity_6_title
import proyecto.shared.generated.resources.suggestions_activity_7_description
import proyecto.shared.generated.resources.suggestions_activity_7_place
import proyecto.shared.generated.resources.suggestions_activity_7_title
import proyecto.shared.generated.resources.suggestions_activity_8_description
import proyecto.shared.generated.resources.suggestions_activity_8_place
import proyecto.shared.generated.resources.suggestions_activity_8_title
import ucb.edu.bo.suggestions.domain.model.Suggestion

internal data class PredefinedActivitySeed(
    val id: Int,
    val validTitles: List<String>,
    val validDescriptions: List<String>,
    val validPlaces: List<String>,
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val placeRes: StringResource,
)

internal val seedActivityResources = mapOf(
    1 to PredefinedActivitySeed(
        1,
        listOf("Deep Work"),
        listOf("Sesión de concentración sin distracciones", "Focus session with no distractions"),
        listOf("Biblioteca", "Library"),
        Res.string.suggestions_activity_1_title,
        Res.string.suggestions_activity_1_description,
        Res.string.suggestions_activity_1_place,
    ),
    2 to PredefinedActivitySeed(
        2,
        listOf("Repaso rápido", "Quick review"),
        listOf("Repasa tus apuntes de la próxima clase", "Review your notes for the next class"),
        listOf("Sala de estudio", "Study room"),
        Res.string.suggestions_activity_2_title,
        Res.string.suggestions_activity_2_description,
        Res.string.suggestions_activity_2_place,
    ),
    3 to PredefinedActivitySeed(
        3,
        listOf("Caminata breve", "Short walk"),
        listOf("Despeja la mente con un paseo corto", "Clear your mind with a short walk"),
        listOf("Jardín Bloque B", "Block B Garden"),
        Res.string.suggestions_activity_3_title,
        Res.string.suggestions_activity_3_description,
        Res.string.suggestions_activity_3_place,
    ),
    4 to PredefinedActivitySeed(
        4,
        listOf("Respiración guiada", "Guided breathing"),
        listOf("Unos minutos de calma antes de clase", "A few minutes of calm before class"),
        listOf("Jardines", "Gardens"),
        Res.string.suggestions_activity_4_title,
        Res.string.suggestions_activity_4_description,
        Res.string.suggestions_activity_4_place,
    ),
    5 to PredefinedActivitySeed(
        5,
        listOf("Tomar un café", "Coffee break"),
        listOf("Charla relajada con compañeros", "Relaxed chat with classmates"),
        listOf("Cafetería", "Cafeteria"),
        Res.string.suggestions_activity_5_title,
        Res.string.suggestions_activity_5_description,
        Res.string.suggestions_activity_5_place,
    ),
    6 to PredefinedActivitySeed(
        6,
        listOf("Partido improvisado", "Pickup game"),
        listOf("Únete a una pichanga en la cancha", "Join a pickup game on the court"),
        listOf("Cancha", "Court"),
        Res.string.suggestions_activity_6_title,
        Res.string.suggestions_activity_6_description,
        Res.string.suggestions_activity_6_place,
    ),
    7 to PredefinedActivitySeed(
        7,
        listOf("Estiramientos", "Stretching"),
        listOf("Activa el cuerpo después de estar sentado", "Get active after sitting"),
        listOf("Patio central", "Main courtyard"),
        Res.string.suggestions_activity_7_title,
        Res.string.suggestions_activity_7_description,
        Res.string.suggestions_activity_7_place,
    ),
    8 to PredefinedActivitySeed(
        8,
        listOf("Trote suave", "Light jog"),
        listOf("Una vuelta rápida al campus", "A quick lap around campus"),
        listOf("Pista", "Track"),
        Res.string.suggestions_activity_8_title,
        Res.string.suggestions_activity_8_description,
        Res.string.suggestions_activity_8_place,
    ),
)

internal sealed interface ResolvedSuggestionMatch {
    data object Unknown : ResolvedSuggestionMatch
    data class Predefined(
        val seed: PredefinedActivitySeed,
        val shouldLocalizeDescription: Boolean,
        val shouldLocalizePlace: Boolean,
    ) : ResolvedSuggestionMatch
}

internal fun Suggestion.resolveLocalizationMatch(): ResolvedSuggestionMatch {
    val seed = seedActivityResources[id]
    if (seed == null || title !in seed.validTitles) {
        return ResolvedSuggestionMatch.Unknown
    }
    val matchesDesc = description in seed.validDescriptions
    val matchesPlace = place in seed.validPlaces
    return ResolvedSuggestionMatch.Predefined(
        seed = seed,
        shouldLocalizeDescription = matchesDesc,
        shouldLocalizePlace = matchesPlace,
    )
}

@Composable
fun Suggestion.localized(): Suggestion {
    return when (val match = resolveLocalizationMatch()) {
        ResolvedSuggestionMatch.Unknown -> this
        is ResolvedSuggestionMatch.Predefined -> copy(
            title = stringResource(match.seed.titleRes),
            description = if (match.shouldLocalizeDescription) stringResource(match.seed.descriptionRes) else description,
            place = if (match.shouldLocalizePlace) stringResource(match.seed.placeRes) else place,
        )
    }
}
