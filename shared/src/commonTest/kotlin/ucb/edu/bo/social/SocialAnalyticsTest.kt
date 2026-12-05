package ucb.edu.bo.social

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ucb.edu.bo.core.analytics.AnalyticsEvents
import ucb.edu.bo.core.analytics.AnalyticsParams
import ucb.edu.bo.core.analytics.FakeAnalyticsTracker
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.core.domain.ObserveConnectivityUseCase
import ucb.edu.bo.core.domain.SyncAllUseCase
import ucb.edu.bo.core.network.ConnectivityObserver
import ucb.edu.bo.core.session.StoredSession
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent
import ucb.edu.bo.discover.domain.repository.DiscoverRepository
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.model.MoodEntry
import ucb.edu.bo.mood.domain.repository.MoodHistoryRepository
import ucb.edu.bo.mood.domain.usecase.SyncMoodsUseCase
import ucb.edu.bo.places.domain.model.CampusPlace
import ucb.edu.bo.places.domain.repository.PlacesRepository
import ucb.edu.bo.signin.data.repository.SessionRepositoryImpl
import ucb.edu.bo.signin.domain.usecase.ObserveCurrentUserUseCase
import ucb.edu.bo.social.domain.model.LiveParticipants
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.model.participantKey
import ucb.edu.bo.social.domain.repository.ParticipationRepository
import ucb.edu.bo.social.domain.repository.SocialRepository
import ucb.edu.bo.social.domain.usecase.CreateActivityUseCase
import ucb.edu.bo.social.domain.usecase.GetSocialActivitiesUseCase
import ucb.edu.bo.social.domain.usecase.JoinActivityUseCase
import ucb.edu.bo.social.domain.usecase.LeaveActivityUseCase
import ucb.edu.bo.social.domain.usecase.ObserveActivityParticipantsUseCase
import ucb.edu.bo.social.presentation.ActivityForm
import ucb.edu.bo.social.presentation.SocialEvent
import ucb.edu.bo.social.presentation.SocialViewModel
import ucb.edu.bo.suggestions.domain.model.Suggestion
import ucb.edu.bo.suggestions.domain.repository.SuggestionsRepository
import ucb.edu.bo.testing.FakeSessionStorage

private const val ACTIVITY_ID = 7

private class SingleActivityRepository : SocialRepository {
    private val activities = mutableListOf(
        SocialActivity(ACTIVITY_ID, "Partido", "", "Cancha", 30, 2, Category.SOCIAL),
    )

    override suspend fun getActivities(): Result<List<SocialActivity>> = Result.success(activities.toList())

    override suspend fun create(activity: SocialActivity): Result<SocialActivity> {
        val created = activity.copy(id = ACTIVITY_ID + 1)
        activities += created
        return Result.success(created)
    }

    override suspend fun sync(): Result<Unit> = Result.success(Unit)
}

private class LiveParticipation : ParticipationRepository {
    private val live = MutableStateFlow<LiveParticipants>(emptyMap())

    override fun observe(): Flow<LiveParticipants> = live

    override suspend fun join(activityId: Int, userId: String): Result<Unit> {
        live.update { it + (activityId to it[activityId].orEmpty() + participantKey(userId)) }
        return Result.success(Unit)
    }

    override suspend fun leave(activityId: Int, userId: String): Result<Unit> {
        live.update { it + (activityId to it[activityId].orEmpty() - participantKey(userId)) }
        return Result.success(Unit)
    }
}

private class EmptySuggestions : SuggestionsRepository {
    override suspend fun getSuggestions(): Result<List<Suggestion>> = Result.success(emptyList())

    override suspend fun getSuggestion(id: Int): Result<Suggestion> = Result.failure(NoSuchElementException())

    override suspend fun sync(): Result<Unit> = Result.success(Unit)
}

private class EmptyPlaces : PlacesRepository {
    override suspend fun getPlaces(): Result<List<CampusPlace>> = Result.success(emptyList())

    override suspend fun sync(): Result<Unit> = Result.success(Unit)
}

private class EmptyDiscover : DiscoverRepository {
    override suspend fun getEvents(tab: EventTab): Result<List<UniversityEvent>> = Result.success(emptyList())

    override suspend fun getEvent(id: Int): Result<UniversityEvent> = Result.failure(NoSuchElementException())

    override suspend fun sync(): Result<Unit> = Result.success(Unit)
}

private class EmptyMoodHistory : MoodHistoryRepository {
    override fun observe(userId: String): Flow<List<MoodEntry>> = flowOf(emptyList())

    override suspend fun save(userId: String, mood: Mood): Result<MoodEntry> =
        Result.success(MoodEntry(id = 1, mood = mood, timestamp = 1))

    override suspend fun sync(userId: String): Result<Unit> = Result.success(Unit)
}

private class AlwaysOnline : ConnectivityObserver {
    override fun observe(): Flow<Boolean> = flowOf(true)
}

private fun socialViewModel(tracker: FakeAnalyticsTracker): SocialViewModel {
    val session = SessionRepositoryImpl(FakeSessionStorage(StoredSession("usuario-1", "ana@ucb.edu.bo")))
    val social = SingleActivityRepository()
    val participation = LiveParticipation()
    return SocialViewModel(
        GetSocialActivitiesUseCase(social),
        ObserveActivityParticipantsUseCase(participation),
        JoinActivityUseCase(participation),
        LeaveActivityUseCase(participation),
        CreateActivityUseCase(social, participation),
        ObserveCurrentUserUseCase(session),
        SyncAllUseCase(
            EmptySuggestions(),
            EmptyPlaces(),
            EmptyDiscover(),
            social,
            SyncMoodsUseCase(EmptyMoodHistory(), session),
        ),
        ObserveConnectivityUseCase(AlwaysOnline()),
        tracker,
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
class SocialAnalyticsTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun unirseRegistraActivityJoinedConIdYCategoria() {
        val tracker = FakeAnalyticsTracker()
        val viewModel = socialViewModel(tracker)

        viewModel.emitEvent(SocialEvent.OnJoinClick(ACTIVITY_ID))

        val event = tracker.events.single()
        assertEquals(AnalyticsEvents.ACTIVITY_JOINED, event.name)
        assertEquals(
            mapOf(
                AnalyticsParams.ACTIVITY_ID to ACTIVITY_ID.toString(),
                AnalyticsParams.CATEGORY to Category.SOCIAL.name,
            ),
            event.params,
        )
    }

    @Test
    fun salirDeUnaActividadNoRegistraEventos() {
        val tracker = FakeAnalyticsTracker()
        val viewModel = socialViewModel(tracker)
        viewModel.emitEvent(SocialEvent.OnJoinClick(ACTIVITY_ID))
        assertTrue(viewModel.state.value.activities.single().joined)
        tracker.clear()

        viewModel.emitEvent(SocialEvent.OnJoinClick(ACTIVITY_ID))

        assertTrue(tracker.events.isEmpty())
        assertEquals(false, viewModel.state.value.activities.single().joined)
    }

    @Test
    fun crearUnaActividadRegistraActivityCreatedConCategoriaYMinutos() {
        val tracker = FakeAnalyticsTracker()
        val viewModel = socialViewModel(tracker)
        viewModel.emitEvent(SocialEvent.OnCreateClick)
        viewModel.emitEvent(
            SocialEvent.OnFormChange(
                ActivityForm(title = "Repaso", place = "Biblioteca", minutes = "45", category = Category.ESTUDIO),
            ),
        )

        viewModel.emitEvent(SocialEvent.OnFormSave)

        val event = tracker.events.single()
        assertEquals(AnalyticsEvents.ACTIVITY_CREATED, event.name)
        assertEquals(
            mapOf(
                AnalyticsParams.CATEGORY to Category.ESTUDIO.name,
                AnalyticsParams.MINUTES to "45",
            ),
            event.params,
        )
    }
}
