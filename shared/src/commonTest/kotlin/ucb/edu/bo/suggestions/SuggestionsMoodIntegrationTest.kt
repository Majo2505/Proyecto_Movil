package ucb.edu.bo.suggestions

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ucb.edu.bo.core.analytics.FakeAnalyticsTracker
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.core.domain.ObserveConnectivityUseCase
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.core.network.ConnectivityObserver
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent
import ucb.edu.bo.discover.domain.repository.DiscoverRepository
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.model.MoodEntry
import ucb.edu.bo.mood.domain.repository.MoodHistoryRepository
import ucb.edu.bo.mood.domain.usecase.GetLastMoodUseCase
import ucb.edu.bo.mood.domain.usecase.ObserveMoodHistoryUseCase
import ucb.edu.bo.mood.domain.usecase.SyncMoodsUseCase
import ucb.edu.bo.places.domain.model.CampusPlace
import ucb.edu.bo.places.domain.repository.PlacesRepository
import ucb.edu.bo.signin.data.repository.SessionRepositoryImpl
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.repository.SocialRepository
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.repository.SuggestionsRepository
import ucb.edu.bo.suggestions.domain.usecase.GetSuggestionsUseCase
import ucb.edu.bo.suggestions.presentation.SuggestionsEvent
import ucb.edu.bo.suggestions.presentation.SuggestionsViewModel
import ucb.edu.bo.testing.FakeSessionStorage

private class MemorySuggestionsRepo(private val items: List<Suggestion>) : SuggestionsRepository {
    override suspend fun getSuggestions(): Result<List<Suggestion>> = Result.success(items)
    override suspend fun getSuggestion(id: Int): Result<Suggestion> =
        items.firstOrNull { it.id == id }?.let { Result.success(it) } ?: Result.failure(NoSuchElementException())
    override suspend fun sync(): Result<Unit> = Result.success(Unit)
}

private class MemoryMoodHistoryRepo : MoodHistoryRepository {
    val userHistories = MutableStateFlow<Map<String, List<MoodEntry>>>(emptyMap())

    override fun observe(userId: String): Flow<List<MoodEntry>> =
        userHistories.map { map -> map[userId] ?: emptyList() }

    fun setHistory(userId: String, entries: List<MoodEntry>) {
        userHistories.value = userHistories.value + (userId to entries)
    }

    override suspend fun save(userId: String, mood: Mood): Result<MoodEntry> {
        val entry = MoodEntry(1, mood, 1)
        val current = userHistories.value[userId] ?: emptyList()
        setHistory(userId, listOf(entry) + current)
        return Result.success(entry)
    }

    override suspend fun sync(userId: String): Result<Unit> = Result.success(Unit)
}

private class MemoryPlacesRepo : PlacesRepository {
    override suspend fun getPlaces(): Result<List<CampusPlace>> = Result.success(emptyList())
    override suspend fun sync(): Result<Unit> = Result.success(Unit)
}

private class MemoryDiscoverRepo : DiscoverRepository {
    override suspend fun getEvents(tab: EventTab): Result<List<UniversityEvent>> = Result.success(emptyList())
    override suspend fun getEvent(id: Int): Result<UniversityEvent> = Result.failure(NoSuchElementException())
    override suspend fun sync(): Result<Unit> = Result.success(Unit)
}

private class MemorySocialRepo : SocialRepository {
    override suspend fun getActivities(): Result<List<SocialActivity>> = Result.success(emptyList())
    override suspend fun create(activity: SocialActivity): Result<SocialActivity> = Result.success(activity)
    override suspend fun sync(): Result<Unit> = Result.success(Unit)
}

private class FakeConnectivityObserver : ConnectivityObserver {
    override fun observe(): Flow<Boolean> = MutableStateFlow(true)
}

@OptIn(ExperimentalCoroutinesApi::class)
class SuggestionsMoodIntegrationTest {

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

    private val createdViewModels = mutableListOf<SuggestionsViewModel>()

    private lateinit var sessionStorage: FakeSessionStorage
    private lateinit var sessionRepo: SessionRepositoryImpl
    private lateinit var moodHistoryRepo: MemoryMoodHistoryRepo
    private lateinit var getLastMoodUseCase: GetLastMoodUseCase

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        sessionStorage = FakeSessionStorage()
        sessionRepo = SessionRepositoryImpl(sessionStorage).apply {
            save(UserModel("user1", "user1@ucb.edu.bo", "token"))
        }
        moodHistoryRepo = MemoryMoodHistoryRepo()
        val observeHistory = ObserveMoodHistoryUseCase(moodHistoryRepo, sessionRepo)
        getLastMoodUseCase = GetLastMoodUseCase(observeHistory)
    }

    @AfterTest
    fun tearDown() {
        createdViewModels.forEach { it.viewModelScope.cancel() }
        createdViewModels.clear()
        Dispatchers.resetMain()
    }

    private fun createViewModel(): SuggestionsViewModel {
        val suggestionsRepo = MemorySuggestionsRepo(sampleSuggestions)
        val getSuggestions = GetSuggestionsUseCase(suggestionsRepo)
        val observeConnectivity = ObserveConnectivityUseCase(FakeConnectivityObserver())
        val syncMoodsUseCase = SyncMoodsUseCase(moodHistoryRepo, sessionRepo)
        val syncAllUseCase = SyncAllUseCase(
            suggestionsRepo,
            MemoryPlacesRepo(),
            MemoryDiscoverRepo(),
            MemorySocialRepo(),
            syncMoodsUseCase,
        )

        val vm = SuggestionsViewModel(
            getSuggestions = getSuggestions,
            getLastMood = getLastMoodUseCase,
            syncAll = syncAllUseCase,
            observeConnectivity = observeConnectivity,
            analytics = FakeAnalyticsTracker(),
        )
        createdViewModels.add(vm)
        return vm
    }

    @Test
    fun usuarioSinMoodMantieneComportamientoOriginal() {
        val vm = createViewModel()
        val state = vm.state.value

        assertNull(state.currentMood)
        val visibleMinutes = state.visible.map { it.minutes }
        assertEquals(visibleMinutes.sorted(), visibleMinutes)
    }

    @Test
    fun cambioReactivoDeMoodActualizaEstadoYSugerenciasVisibles() {
        val vm = createViewModel()

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.CANSADO, 1)))

        val stateCansado = vm.state.value
        assertEquals(Mood.CANSADO, stateCansado.currentMood)
        assertEquals(Category.RELAX, stateCansado.visible[0].category)

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(2, Mood.ENERGETICO, 2)))

        val stateEnergetico = vm.state.value
        assertEquals(Mood.ENERGETICO, stateEnergetico.currentMood)
        assertEquals(Category.ENERGIA, stateEnergetico.visible[0].category)
    }

    @Test
    fun conservaFiltrosManualesPorDuracionYCategoria() {
        val vm = createViewModel()
        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.CANSADO, 1)))

        vm.emitEvent(SuggestionsEvent.OnDurationClick(15))
        vm.emitEvent(SuggestionsEvent.OnCategoryClick(Category.ESTUDIO))

        val state = vm.state.value
        assertEquals(15, state.maxMinutes)
        assertEquals(Category.ESTUDIO, state.category)
        assertTrue(state.visible.all { it.category == Category.ESTUDIO && it.minutes <= 15 })
    }

    @Test
    fun combinacionDeFiltrosDeCategoriaYDuracion() {
        val vm = createViewModel()
        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.ENERGETICO, 1)))

        vm.emitEvent(SuggestionsEvent.OnCategoryClick(Category.ENERGIA))
        vm.emitEvent(SuggestionsEvent.OnDurationClick(10))

        val state = vm.state.value
        assertEquals(1, state.visible.size)
        assertEquals(7, state.visible[0].id)
        assertEquals(Category.ENERGIA, state.visible[0].category)
        assertEquals(10, state.visible[0].minutes)
    }

    @Test
    fun alCerrarSesionSeLimpiaElMoodYSugerenciasVuelvenAOrdenPorDefecto() {
        val vm = createViewModel()
        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.SOCIAL, 1)))

        assertEquals(Mood.SOCIAL, vm.state.value.currentMood)

        sessionRepo.clear()

        val stateLogout = vm.state.value
        assertNull(stateLogout.currentMood)
        val minutesList = stateLogout.visible.map { it.minutes }
        assertEquals(minutesList.sorted(), minutesList)
    }

    @Test
    fun cambiarDeUsuarioNoMantieneElMoodEnSuggestions() {
        val vm = createViewModel()
        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.ENFOCADO, 1)))
        assertEquals(Mood.ENFOCADO, vm.state.value.currentMood)

        sessionRepo.save(UserModel("user2", "user2@ucb.edu.bo", "token"))

        assertNull(vm.state.value.currentMood)
    }
}
