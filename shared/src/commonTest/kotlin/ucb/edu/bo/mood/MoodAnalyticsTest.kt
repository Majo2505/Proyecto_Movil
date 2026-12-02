package ucb.edu.bo.mood

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ucb.edu.bo.core.analytics.AnalyticsEvents
import ucb.edu.bo.core.analytics.AnalyticsParams
import ucb.edu.bo.core.analytics.AnalyticsScreens
import ucb.edu.bo.core.analytics.FakeAnalyticsTracker
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.repository.MoodRepository
import ucb.edu.bo.mood.domain.usecase.GetMoodsUseCase
import ucb.edu.bo.mood.presentation.MoodEvent
import ucb.edu.bo.mood.presentation.MoodViewModel

private class FakeMoodRepository : MoodRepository {
    override suspend fun getMoods(): Result<List<Mood>> = Result.success(Mood.entries.toList())
}

@OptIn(ExperimentalCoroutinesApi::class)
class MoodAnalyticsTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun abrirMoodRegistraScreenView() {
        val tracker = FakeAnalyticsTracker()

        MoodViewModel(GetMoodsUseCase(FakeMoodRepository()), tracker)

        val event = tracker.events.single()
        assertEquals(AnalyticsEvents.SCREEN_VIEW, event.name)
        assertEquals(AnalyticsScreens.MOOD, event.params[AnalyticsParams.SCREEN_NAME])
    }

    @Test
    fun elegirMoodRegistraMoodSelected() {
        val tracker = FakeAnalyticsTracker()
        val viewModel = MoodViewModel(GetMoodsUseCase(FakeMoodRepository()), tracker)

        viewModel.emitEvent(MoodEvent.OnMoodSelected(Mood.CANSADO))

        val event = tracker.events.last()
        assertEquals(AnalyticsEvents.MOOD_SELECTED, event.name)
        assertEquals(Mood.CANSADO.name, event.params[AnalyticsParams.MOOD])
    }
}