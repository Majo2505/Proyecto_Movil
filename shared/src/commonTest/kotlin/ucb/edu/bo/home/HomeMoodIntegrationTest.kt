package ucb.edu.bo.home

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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ucb.edu.bo.core.analytics.FakeAnalyticsTracker
import ucb.edu.bo.core.config.data.datasource.RemoteConfigDataSource
import ucb.edu.bo.core.config.data.repository.AppConfigRepositoryImpl
import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.config.domain.usecase.GetAppConfigUseCase
import ucb.edu.bo.core.config.domain.usecase.ObserveAppConfigUseCase
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.core.domain.ObserveConnectivityUseCase
import ucb.edu.bo.core.network.ConnectivityObserver
import ucb.edu.bo.core.time.LocalMoment
import ucb.edu.bo.core.time.LocalTimeProvider
import ucb.edu.bo.home.domain.usecase.GetHomeSuggestionsUseCase
import ucb.edu.bo.home.presentation.HomeViewModel
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.model.MoodEntry
import ucb.edu.bo.mood.domain.repository.MoodHistoryRepository
import ucb.edu.bo.mood.domain.usecase.GetLastMoodUseCase
import ucb.edu.bo.mood.domain.usecase.ObserveMoodHistoryUseCase
import ucb.edu.bo.schedule.domain.model.ClassSession
import ucb.edu.bo.schedule.domain.repository.ScheduleRepository
import ucb.edu.bo.schedule.domain.usecase.GetScheduleStatusUseCase
import ucb.edu.bo.schedule.domain.usecase.ObserveScheduleUseCase
import ucb.edu.bo.signin.data.repository.SessionRepositoryImpl
import ucb.edu.bo.signin.domain.model.UserModel
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.repository.SuggestionsRepository
import ucb.edu.bo.suggestions.domain.usecase.PrioritizeSuggestionsUseCase
import ucb.edu.bo.testing.FakeSessionStorage

private class MemoryScheduleRepo(sessions: List<ClassSession> = emptyList()) : ScheduleRepository {
    private val flow = MutableStateFlow(sessions)
    override fun observe(userId: String): Flow<List<ClassSession>> = flow
    override suspend fun getAll(userId: String): Result<List<ClassSession>> = Result.success(flow.value)
    override suspend fun add(userId: String, sessions: List<ClassSession>): Result<Unit> = Result.success(Unit)
    override suspend fun delete(id: Long): Result<Unit> = Result.success(Unit)
}

private class MemorySuggestionsRepo(private val items: List<Suggestion>) : SuggestionsRepository {
    var queryCount = 0
        private set

    override suspend fun getSuggestions(): Result<List<Suggestion>> {
        queryCount++
        return Result.success(items)
    }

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

private class FakeConnectivityObserver : ConnectivityObserver {
    override fun observe(): Flow<Boolean> = MutableStateFlow(true)
}

private class FakeRemoteConfig : RemoteConfigDataSource {
    override suspend fun fetchAndGetConfig(): AppConfig = AppConfig.DEFAULT
    override fun observeConfig(): Flow<AppConfig> = flowOf(AppConfig.DEFAULT)
}

private class FakeTimeProvider(var moment: LocalMoment = LocalMoment(1, 10 * 60)) : LocalTimeProvider {
    override fun now(): LocalMoment = moment
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeMoodIntegrationTest {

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

    private val createdViewModels = mutableListOf<HomeViewModel>()

    private lateinit var sessionStorage: FakeSessionStorage
    private lateinit var sessionRepo: SessionRepositoryImpl
    private lateinit var moodHistoryRepo: MemoryMoodHistoryRepo
    private lateinit var getLastMoodUseCase: GetLastMoodUseCase
    private lateinit var suggestionsRepo: MemorySuggestionsRepo
    private lateinit var scheduleRepo: MemoryScheduleRepo
    private lateinit var fakeTimeProvider: FakeTimeProvider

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
        suggestionsRepo = MemorySuggestionsRepo(sampleSuggestions)
        scheduleRepo = MemoryScheduleRepo()
        fakeTimeProvider = FakeTimeProvider()
    }

    @AfterTest
    fun tearDown() {
        createdViewModels.forEach { it.viewModelScope.cancel() }
        createdViewModels.clear()
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HomeViewModel {
        val observeSchedule = ObserveScheduleUseCase(scheduleRepo, sessionRepo)
        val getScheduleStatus = GetScheduleStatusUseCase(fakeTimeProvider)
        val getSuggestions = GetHomeSuggestionsUseCase(suggestionsRepo)
        val prioritizeSuggestions = PrioritizeSuggestionsUseCase()
        val observeConnectivity = ObserveConnectivityUseCase(FakeConnectivityObserver())
        val configRepo = AppConfigRepositoryImpl(FakeRemoteConfig())
        val getAppConfig = GetAppConfigUseCase(configRepo)
        val observeAppConfig = ObserveAppConfigUseCase(configRepo)

        val vm = HomeViewModel(
            observeSchedule = observeSchedule,
            getScheduleStatus = getScheduleStatus,
            getSuggestions = getSuggestions,
            prioritizeSuggestions = prioritizeSuggestions,
            getLastMood = getLastMoodUseCase,
            observeConnectivity = observeConnectivity,
            getAppConfig = getAppConfig,
            observeAppConfig = observeAppConfig,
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
        assertEquals(sampleSuggestions, state.suggestions)
    }

    @Test
    fun cambioReactivoDeMoodActualizaRecomendacionesEnHome() {
        val vm = createViewModel()

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.CANSADO, 1)))

        val stateCansado = vm.state.value
        assertEquals(Mood.CANSADO, stateCansado.currentMood)
        assertEquals(Category.RELAX, stateCansado.suggestions[0].category)

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(2, Mood.ENFOCADO, 2)))

        val stateEnfocado = vm.state.value
        assertEquals(Mood.ENFOCADO, stateEnfocado.currentMood)
        assertEquals(Category.ESTUDIO, stateEnfocado.suggestions[0].category)
    }

    @Test
    fun cambioDeMoodConSusCuatroCategoriasCorrectas() {
        val vm = createViewModel()

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.CANSADO, 1)))
        assertEquals(Category.RELAX, vm.state.value.suggestions[0].category)

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(2, Mood.ENFOCADO, 2)))
        assertEquals(Category.ESTUDIO, vm.state.value.suggestions[0].category)

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(3, Mood.ENERGETICO, 3)))
        assertEquals(Category.ENERGIA, vm.state.value.suggestions[0].category)

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(4, Mood.SOCIAL, 4)))
        assertEquals(Category.SOCIAL, vm.state.value.suggestions[0].category)
    }

    @Test
    fun recuperaOrdenOriginalCuandoMoodVuelveANull() {
        val vm = createViewModel()

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.CANSADO, 1)))
        assertEquals(Category.RELAX, vm.state.value.suggestions[0].category)

        moodHistoryRepo.setHistory("user1", emptyList())

        val stateNull = vm.state.value
        assertNull(stateNull.currentMood)
        assertEquals(sampleSuggestions, stateNull.suggestions)
    }

    @Test
    fun alCerrarSesionOCambiarDeUsuarioSeLimpiaElMood() {
        val vm = createViewModel()

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.ENERGETICO, 1)))
        assertEquals(Mood.ENERGETICO, vm.state.value.currentMood)

        sessionRepo.clear()

        val stateLogout = vm.state.value
        assertNull(stateLogout.currentMood)
        assertEquals(sampleSuggestions, stateLogout.suggestions)
    }

    @Test
    fun aislamientoDeHistorialesPorUsuarioEnRepositorio() {
        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.CANSADO, 1)))
        moodHistoryRepo.setHistory("user2", listOf(MoodEntry(2, Mood.SOCIAL, 2)))

        val vmUser1 = createViewModel()
        assertEquals(Mood.CANSADO, vmUser1.state.value.currentMood)

        sessionRepo.save(UserModel("user2", "user2@ucb.edu.bo", "token"))

        val vmUser2 = createViewModel()
        assertEquals(Mood.SOCIAL, vmUser2.state.value.currentMood)
    }

    @Test
    fun cambiarDeUsuarioNoMantieneElMoodDelUsuarioAnterior() {
        val vm = createViewModel()
        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.ENFOCADO, 1)))
        assertEquals(Mood.ENFOCADO, vm.state.value.currentMood)

        sessionRepo.save(UserModel("user2", "user2@ucb.edu.bo", "token"))

        assertNull(vm.state.value.currentMood)
    }

    @Test
    fun usuarioConMoodPrevioCargaSugerenciasYaPriorizadas() {
        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.ENFOCADO, 1)))

        val vm = createViewModel()

        assertEquals(Mood.ENFOCADO, vm.state.value.currentMood)
        assertEquals(Category.ESTUDIO, vm.state.value.suggestions[0].category)
    }

    @Test
    fun respetaTiempoLibreRealCalculadoPorScheduleStatus() {
        val classSessions = listOf(
            ClassSession(1, "Matemáticas", "A-1", 1, 8 * 60, 10 * 60),
            ClassSession(2, "Física", "A-2", 1, 10 * 60 + 20, 12 * 60),
        )
        scheduleRepo = MemoryScheduleRepo(classSessions)
        fakeTimeProvider.moment = LocalMoment(1, 10 * 60 + 5)

        val vm = createViewModel()

        val state = vm.state.value
        assertTrue(state.suggestions.isNotEmpty())
        assertTrue(state.suggestions.all { it.minutes <= 15 })
        assertEquals(listOf(2, 4, 5, 7), state.suggestions.map { it.id })
    }

    @Test
    fun conservaLimiteDeRemoteConfigDespuesDePriorizar() {
        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.CANSADO, 1)))

        val vm = createViewModel()
        val limit = vm.state.value.appConfig.maxSugerenciasHome

        val visibleInHome = vm.state.value.suggestions.take(limit)
        assertEquals(limit, visibleInHome.size)
        assertEquals(Category.RELAX, visibleInHome[0].category)
    }

    @Test
    fun cambioDeMoodNoProvocaConsultasAdicionalesAlRepositorio() {
        val vm = createViewModel()
        assertEquals(1, suggestionsRepo.queryCount)
        assertNull(vm.state.value.currentMood)

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(1, Mood.CANSADO, 1)))
        assertEquals(Mood.CANSADO, vm.state.value.currentMood)
        assertEquals(1, suggestionsRepo.queryCount)

        moodHistoryRepo.setHistory("user1", listOf(MoodEntry(2, Mood.ENFOCADO, 2)))
        assertEquals(Mood.ENFOCADO, vm.state.value.currentMood)
        assertEquals(1, suggestionsRepo.queryCount)
    }
}
