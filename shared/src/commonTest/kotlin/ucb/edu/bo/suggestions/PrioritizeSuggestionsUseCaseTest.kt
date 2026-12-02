package ucb.edu.bo.suggestions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.usecase.PrioritizeSuggestionsUseCase

class PrioritizeSuggestionsUseCaseTest {

    private val prioritize = PrioritizeSuggestionsUseCase()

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
    fun moodCansadoPriorizaRelax() {
        val result = prioritize(sampleSuggestions, Mood.CANSADO)
        assertEquals(Category.RELAX, result[0].category)
        assertEquals(Category.RELAX, result[1].category)
        assertEquals(4, result[0].id)
        assertEquals(3, result[1].id)
    }

    @Test
    fun moodEnfocadoPriorizaEstudio() {
        val result = prioritize(sampleSuggestions, Mood.ENFOCADO)
        assertEquals(Category.ESTUDIO, result[0].category)
        assertEquals(Category.ESTUDIO, result[1].category)
        assertEquals(2, result[0].id)
        assertEquals(1, result[1].id)
    }

    @Test
    fun moodEnergeticoPriorizaSocial() {
        val result = prioritize(sampleSuggestions, Mood.ENERGETICO)
        assertEquals(Category.SOCIAL, result[0].category)
        assertEquals(Category.SOCIAL, result[1].category)
        assertEquals(5, result[0].id)
        assertEquals(6, result[1].id)
    }

    @Test
    fun moodSocialPriorizaEnergia() {
        val result = prioritize(sampleSuggestions, Mood.SOCIAL)
        assertEquals(Category.ENERGIA, result[0].category)
        assertEquals(Category.ENERGIA, result[1].category)
        assertEquals(7, result[0].id)
        assertEquals(8, result[1].id)
    }

    @Test
    fun moodNullConservaComportamientoOriginal() {
        val result = prioritize(sampleSuggestions, null)
        assertEquals(sampleSuggestions, result)
    }

    @Test
    fun listaVaciaDevuelveListaVacia() {
        val result = prioritize(emptyList(), Mood.CANSADO)
        assertEquals(emptyList(), result)
    }

    @Test
    fun ningunaSugerenciaCoincideConElMood() {
        val onlyEstudio = sampleSuggestions.filter { it.category == Category.ESTUDIO }
        val result = prioritize(onlyEstudio, Mood.CANSADO)
        assertEquals(2, result.size)
        assertEquals(listOf(2, 1), result.map { it.id })
    }

    @Test
    fun todasLasSugerenciasCoincidenConElMood() {
        val onlyRelax = sampleSuggestions.filter { it.category == Category.RELAX }
        val result = prioritize(onlyRelax, Mood.CANSADO)
        assertEquals(2, result.size)
        assertEquals(listOf(4, 3), result.map { it.id })
    }

    @Test
    fun recomendacionesAparecenPrimeroYDemasPermanecenDisponibles() {
        val result = prioritize(sampleSuggestions, Mood.CANSADO)
        assertEquals(sampleSuggestions.size, result.size)
        assertEquals(sampleSuggestions.map { it.id }.toSet(), result.map { it.id }.toSet())
        val firstTwoCategories = result.take(2).map { it.category }.toSet()
        assertEquals(setOf(Category.RELAX), firstTwoCategories)
    }

    @Test
    fun conservaOrdenEsperadoPorDuracionDentroDeCadaGrupo() {
        val result = prioritize(sampleSuggestions, Mood.CANSADO)
        val relaxGroup = result.filter { it.category == Category.RELAX }
        val otherGroup = result.filter { it.category != Category.RELAX }
        assertEquals(listOf(10, 25), relaxGroup.map { it.minutes })
        assertEquals(listOf(10, 15, 15, 25, 25, 30), otherGroup.map { it.minutes })
    }

    @Test
    fun respetaFiltrosPorDuracion() {
        val filtered = sampleSuggestions.filter { it.minutes <= 15 }
        val result = prioritize(filtered, Mood.CANSADO)
        assertTrue(result.all { it.minutes <= 15 })
        assertEquals(Category.RELAX, result[0].category)
        assertEquals(4, result[0].id)
    }

    @Test
    fun respetaFiltrosPorCategoria() {
        val filtered = sampleSuggestions.filter { it.category == Category.ESTUDIO }
        val result = prioritize(filtered, Mood.CANSADO)
        assertTrue(result.all { it.category == Category.ESTUDIO })
    }

    @Test
    fun respetaFiltrosCombinadosCategoriaYDuracion() {
        val filtered = sampleSuggestions.filter { it.category == Category.SOCIAL && it.minutes <= 20 }
        val result = prioritize(filtered, Mood.ENERGETICO)
        assertEquals(1, result.size)
        assertEquals(5, result[0].id)
    }

    @Test
    fun respetaTiempoLibreDeHome() {
        val maxMinutes = 20
        val filteredByGap = sampleSuggestions.filter { it.minutes <= maxMinutes }
        val result = prioritize(filteredByGap, Mood.CANSADO)
        assertTrue(result.all { it.minutes <= maxMinutes })
        assertEquals(Category.RELAX, result[0].category)
        assertEquals(4, result[0].id)
    }

    @Test
    fun priorizaAntesDelLimiteMaxSugerenciasHome() {
        val maxHomeItems = 3
        val prioritized = prioritize(sampleSuggestions, Mood.CANSADO)
        val visibleInHome = prioritized.take(maxHomeItems)
        assertEquals(3, visibleInHome.size)
        assertEquals(Category.RELAX, visibleInHome[0].category)
        assertEquals(Category.RELAX, visibleInHome[1].category)
    }

    @Test
    fun noDuplicaNiEliminaElementos() {
        val result = prioritize(sampleSuggestions, Mood.ENERGETICO)
        assertEquals(sampleSuggestions.size, result.size)
        assertEquals(sampleSuggestions.map { it.id }.sorted(), result.map { it.id }.sorted())
    }

    @Test
    fun ordenEstableAnteValoresIguales() {
        val equalDuration = listOf(
            Suggestion(10, "Actividad A", "", "", 15, Category.RELAX),
            Suggestion(5, "Actividad B", "", "", 15, Category.RELAX),
        )
        val result = prioritize(equalDuration, Mood.CANSADO)
        assertEquals(listOf(10, 5), result.map { it.id })
    }

    @Test
    fun cambioDeMoodActualizaLasRecomendaciones() {
        val result1 = prioritize(sampleSuggestions, Mood.CANSADO)
        val result2 = prioritize(sampleSuggestions, Mood.ENFOCADO)
        assertEquals(Category.RELAX, result1[0].category)
        assertEquals(Category.ESTUDIO, result2[0].category)
    }
}
