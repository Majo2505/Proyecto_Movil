package ucb.edu.bo.suggestions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.presentation.ResolvedSuggestionMatch
import ucb.edu.bo.suggestions.presentation.resolveLocalizationMatch

class SuggestionLocalizationTest {

    @Test
    fun reconoceActividadPredefinidaCompleta() {
        val predefined = Suggestion(
            id = 4,
            title = "Respiración guiada",
            description = "Unos minutos de calma antes de clase",
            place = "Jardines",
            minutes = 10,
            category = Category.RELAX,
        )

        val match = predefined.resolveLocalizationMatch()

        assertIs<ResolvedSuggestionMatch.Predefined>(match)
        assertTrue(match.shouldLocalizeDescription)
        assertTrue(match.shouldLocalizePlace)
        assertEquals(4, match.seed.id)
    }

    @Test
    fun reconoceActividadPredefinidaEnIngles() {
        val predefinedEn = Suggestion(
            id = 4,
            title = "Guided breathing",
            description = "A few minutes of calm before class",
            place = "Gardens",
            minutes = 10,
            category = Category.RELAX,
        )

        val match = predefinedEn.resolveLocalizationMatch()

        assertIs<ResolvedSuggestionMatch.Predefined>(match)
        assertTrue(match.shouldLocalizeDescription)
        assertTrue(match.shouldLocalizePlace)
    }

    @Test
    fun ignoraActividadDesconocida() {
        val unknown = Suggestion(
            id = 99,
            title = "Taller de Robótica",
            description = "Sesión práctica en laboratorio",
            place = "Bloque F",
            minutes = 45,
            category = Category.ESTUDIO,
        )

        val match = unknown.resolveLocalizationMatch()

        assertEquals(ResolvedSuggestionMatch.Unknown, match)
    }

    @Test
    fun conservaLugarActualizadoRemotamenteEnFirebase() {
        val placeUpdated = Suggestion(
            id = 4,
            title = "Respiración guiada",
            description = "Unos minutos de calma antes de clase",
            place = "Jardín Oriental (Remoto)",
            minutes = 10,
            category = Category.RELAX,
        )

        val match = placeUpdated.resolveLocalizationMatch()

        assertIs<ResolvedSuggestionMatch.Predefined>(match)
        assertTrue(match.shouldLocalizeDescription)
        assertFalse(match.shouldLocalizePlace)
    }

    @Test
    fun conservaDescripcionActualizadaRemotamenteEnFirebase() {
        val descUpdated = Suggestion(
            id = 4,
            title = "Respiración guiada",
            description = "Nueva técnica de meditación guiada 2026",
            place = "Jardines",
            minutes = 10,
            category = Category.RELAX,
        )

        val match = descUpdated.resolveLocalizationMatch()

        assertIs<ResolvedSuggestionMatch.Predefined>(match)
        assertTrue(match.shouldLocalizePlace)
        assertFalse(match.shouldLocalizeDescription)
    }
}
