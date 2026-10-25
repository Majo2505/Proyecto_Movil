package ucb.edu.bo.home

import kotlin.test.Test
import kotlin.test.assertEquals
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.home.domain.usecase.GetHomeSuggestionsUseCase
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.repository.SuggestionsRepository
import ucb.edu.bo.testing.runSuspending

private class FixedSuggestions(private val items: List<Suggestion>) : SuggestionsRepository {
    override suspend fun getSuggestions(): Result<List<Suggestion>> = Result.success(items)

    override suspend fun getSuggestion(id: Int): Result<Suggestion> =
        items.firstOrNull { it.id == id }?.let { Result.success(it) } ?: Result.failure(NoSuchElementException())

    override suspend fun sync(): Result<Unit> = Result.success(Unit)
}

private fun suggestion(id: Int, minutes: Int) =
    Suggestion(id, "Sugerencia $id", "Descripcion", "Biblioteca", minutes, Category.ESTUDIO)

class HomeSuggestionsTest {

    private val useCase = GetHomeSuggestionsUseCase(
        FixedSuggestions(listOf(suggestion(1, 10), suggestion(2, 40), suggestion(3, 15), suggestion(4, 25), suggestion(5, 5))),
    )

    @Test
    fun soloSugiereLoQueEntraEnLaBrecha() {
        val result = runSuspending { useCase(20) }.getOrThrow()

        assertEquals(listOf(1, 3, 5), result.map { it.id })
    }

    @Test
    fun sinBrechaDevuelveComoMaximoTres() {
        val result = runSuspending { useCase(null) }.getOrThrow()

        assertEquals(listOf(1, 2, 3), result.map { it.id })
    }
}
