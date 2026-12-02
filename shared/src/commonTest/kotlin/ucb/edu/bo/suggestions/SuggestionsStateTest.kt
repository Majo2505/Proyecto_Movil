package ucb.edu.bo.suggestions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.presentation.SuggestionsState

class SuggestionsStateTest {

    private val sampleSuggestions = listOf(
        Suggestion(1, "Deep Work", "Concentración", "Biblioteca", 25, Category.ESTUDIO),
        Suggestion(2, "Repaso rápido", "Repaso", "Sala de estudio", 15, Category.ESTUDIO),
        Suggestion(3, "Caminata breve", "Paseo", "Jardín Bloque B", 25, Category.RELAX),
        Suggestion(4, "Respiración guiada", "Calma", "Jardines", 10, Category.RELAX),
        Suggestion(5, "Tomar un café", "Charla", "Cafetería", 15, Category.SOCIAL),
        Suggestion(6, "Partido improvisado", "Pichanga", "Cancha", 30, Category.SOCIAL),
        Suggestion(7, "Estiramientos", "Activar cuerpo", "Patio central", 10, Category.ENERGIA),
        Suggestion(8, "Trote suave", "Vuelta al campus", "Pista", 25, Category.ENERGIA),
    )

    @Test
    fun stateVisibleConMoodPriorizaRELAX() {
        val state = SuggestionsState(
            all = sampleSuggestions,
            currentMood = Mood.CANSADO,
        )

        val visible = state.visible
        assertEquals(Category.RELAX, visible[0].category)
        assertEquals(Category.RELAX, visible[1].category)
        assertEquals(4, visible[0].id)
        assertEquals(3, visible[1].id)
    }

    @Test
    fun stateVisibleConFiltroMaxMinutesAplicaFiltroYPrioriza() {
        val state = SuggestionsState(
            all = sampleSuggestions,
            maxMinutes = 15,
            currentMood = Mood.CANSADO,
        )

        val visible = state.visible
        assertTrue(visible.all { it.minutes <= 15 })
        assertEquals(Category.RELAX, visible[0].category)
        assertEquals(4, visible[0].id)
    }

    @Test
    fun stateVisibleConFiltroCategoriaIndividualDesactivaSeccionPersonalizada() {
        val state = SuggestionsState(
            all = sampleSuggestions,
            category = Category.ESTUDIO,
            currentMood = Mood.CANSADO,
        )

        val visible = state.visible
        assertTrue(visible.all { it.category == Category.ESTUDIO })
        assertEquals(listOf(2, 1), visible.map { it.id })
    }

    @Test
    fun stateVisibleSinMoodOrdenaPorMinutos() {
        val state = SuggestionsState(
            all = sampleSuggestions,
            currentMood = null,
        )

        val visible = state.visible
        val minutesList = visible.map { it.minutes }
        assertEquals(minutesList.sorted(), minutesList)
    }

    @Test
    fun stateVisibleConListaVaciaDevuelveVacio() {
        val state = SuggestionsState(
            all = emptyList(),
            currentMood = Mood.CANSADO,
        )

        assertTrue(state.visible.isEmpty())
    }

    @Test
    fun diferenciaListaVaciaDeListaSinCoincidenciasDeMood() {
        val stateEmpty = SuggestionsState(all = emptyList(), currentMood = Mood.CANSADO)
        val stateNoMatch = SuggestionsState(
            all = sampleSuggestions.filter { it.category == Category.ESTUDIO },
            currentMood = Mood.CANSADO,
        )

        assertTrue(stateEmpty.all.isEmpty())
        assertTrue(stateEmpty.visible.isEmpty())

        assertTrue(stateNoMatch.all.isNotEmpty())
        assertTrue(stateNoMatch.visible.isNotEmpty())
        assertTrue(stateNoMatch.visible.none { it.category == Category.RELAX })
    }
}
