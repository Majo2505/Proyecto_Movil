package ucb.edu.bo.mood

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ucb.edu.bo.core.analytics.AnalyticsEvents
import ucb.edu.bo.core.analytics.AnalyticsParams
import ucb.edu.bo.core.analytics.AnalyticsScreens
import ucb.edu.bo.core.analytics.FakeAnalyticsTracker
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.mood.domain.model.MoodEntry
import ucb.edu.bo.mood.domain.repository.MoodHistoryRepository
import ucb.edu.bo.mood.domain.repository.MoodRepository
import ucb.edu.bo.mood.domain.usecase.GetMoodsUseCase
import ucb.edu.bo.mood.domain.usecase.SaveMoodUseCase
import ucb.edu.bo.mood.presentation.MoodEvent
import ucb.edu.bo.mood.presentation.MoodViewModel
import ucb.edu.bo.signin.data.repository.SessionRepositoryImpl
import ucb.edu.bo.testing.FakeSessionStorage

private class FakeMoodRepository : MoodRepository {
    override suspend fun getMoods(): Result<List<Mood>> = Result.success(Mood.entries.toList())
}

private class FakeMoodHistoryRepository : MoodHistoryRepository {
    override fun observe(userId: String): Flow<List<MoodEntry>> = flowOf(emptyList())

    override suspend fun save(userId: String, mood: Mood): Result<MoodEntry> =
        Result.success(MoodEntry(id = 1, mood = mood, timestamp = 1))

    override suspend fun sync(userId: String): Result<Unit> = Result.success(Unit)
}

private fun moodViewModel(tracker: FakeAnalyticsTracker) = MoodViewModel(
    GetMoodsUseCase(FakeMoodRepository()),
    tracker,
    SaveMoodUseCase(FakeMoodHistoryRepository(), SessionRepositoryImpl(FakeSessionStorage())),
)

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

        moodViewModel(tracker)

        val event = tracker.events.single()
        assertEquals(AnalyticsEvents.SCREEN_VIEW, event.name)
        assertEquals(AnalyticsScreens.MOOD, event.params[AnalyticsParams.SCREEN_NAME])
    }

    @Test
    fun elegirMoodRegistraMoodSelected() {
        val tracker = FakeAnalyticsTracker()
        val viewModel = moodViewModel(tracker)

        viewModel.emitEvent(MoodEvent.OnMoodSelected(Mood.CANSADO))

        val event = tracker.events.last()
        assertEquals(AnalyticsEvents.MOOD_SELECTED, event.name)
        assertEquals(Mood.CANSADO.name, event.params[AnalyticsParams.MOOD])
    }
}