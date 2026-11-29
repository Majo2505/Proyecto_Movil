package ucb.edu.bo.core.analytics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AnalyticsTrackerTest {

    @Test
    fun logEventGuardaNombreYParametros() {
        val tracker = FakeAnalyticsTracker()

        tracker.logEvent(AnalyticsEvents.MOOD_SELECTED, mapOf(AnalyticsParams.MOOD to "TIRED"))

        assertEquals(
            listOf(TrackedEvent(AnalyticsEvents.MOOD_SELECTED, mapOf(AnalyticsParams.MOOD to "TIRED"))),
            tracker.events,
        )
    }

    @Test
    fun logScreenRegistraScreenViewConElNombre() {
        val tracker = FakeAnalyticsTracker()

        tracker.logScreen(AnalyticsScreens.HOME)

        assertEquals(AnalyticsEvents.SCREEN_VIEW, tracker.events.single().name)
        assertEquals(AnalyticsScreens.HOME, tracker.events.single().params[AnalyticsParams.SCREEN_NAME])
    }

    @Test
    fun setUserIdYClearReinicianElEstado() {
        val tracker = FakeAnalyticsTracker()

        tracker.setUserId("user-1")
        tracker.logEvent(AnalyticsEvents.LOGOUT)
        assertEquals("user-1", tracker.userId)

        tracker.clear()
        assertTrue(tracker.events.isEmpty())
        assertNull(tracker.userId)
    }
}