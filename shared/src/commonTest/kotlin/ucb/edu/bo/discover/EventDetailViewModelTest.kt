package ucb.edu.bo.discover

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ucb.edu.bo.core.analytics.AnalyticsEvents
import ucb.edu.bo.core.analytics.AnalyticsParams
import ucb.edu.bo.core.analytics.FakeAnalyticsTracker
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.discover.data.repository.InMemoryFavoriteEventsRepository
import ucb.edu.bo.discover.domain.model.EventTab
import ucb.edu.bo.discover.domain.model.UniversityEvent
import ucb.edu.bo.discover.domain.repository.DiscoverRepository
import ucb.edu.bo.discover.domain.usecase.GetEventUseCase
import ucb.edu.bo.discover.domain.usecase.ObserveFavoriteEventsUseCase
import ucb.edu.bo.discover.domain.usecase.ToggleFavoriteEventUseCase
import ucb.edu.bo.discover.presentation.EventDetailEvent
import ucb.edu.bo.discover.presentation.EventDetailViewModel

private val sample = UniversityEvent(4, "Charla", "10:00", "Auditorio", Category.ESTUDIO, EventTab.HOY)

private class FakeDiscoverRepository : DiscoverRepository {
    override suspend fun getEvents(tab: EventTab): Result<List<UniversityEvent>> = Result.success(listOf(sample))

    override suspend fun getEvent(id: Int): Result<UniversityEvent> = Result.success(sample)

    override suspend fun sync(): Result<Unit> = Result.success(Unit)
}

@OptIn(ExperimentalCoroutinesApi::class)
class EventDetailViewModelTest {

    private val tracker = FakeAnalyticsTracker()
    private val favorites = InMemoryFavoriteEventsRepository()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = EventDetailViewModel(
        GetEventUseCase(FakeDiscoverRepository()),
        ObserveFavoriteEventsUseCase(favorites),
        ToggleFavoriteEventUseCase(favorites),
        tracker,
    )

    @Test
    fun abrirUnEventoRegistraEventOpened() {
        viewModel().emitEvent(EventDetailEvent.OnLoad(4))

        val event = tracker.events.single()
        assertEquals(AnalyticsEvents.EVENT_OPENED, event.name)
        assertEquals("4", event.params[AnalyticsParams.EVENT_ID])
    }

    @Test
    fun elCorazonAlternaElFavorito() {
        val viewModel = viewModel()
        viewModel.emitEvent(EventDetailEvent.OnLoad(4))

        viewModel.emitEvent(EventDetailEvent.OnFavoriteClick)
        assertTrue(viewModel.state.value.isFavorite)

        viewModel.emitEvent(EventDetailEvent.OnFavoriteClick)
        assertFalse(viewModel.state.value.isFavorite)
    }
}
