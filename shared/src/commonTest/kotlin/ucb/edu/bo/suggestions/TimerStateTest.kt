package ucb.edu.bo.suggestions

import kotlin.test.Test
import kotlin.test.assertEquals
import ucb.edu.bo.suggestions.presentation.TimerState

class TimerStateTest {

    @Test
    fun formateaElTiempoRestanteYCalculaElAvance() {
        val state = TimerState(totalSeconds = 25 * 60, remainingSeconds = 10 * 60)

        assertEquals("10:00", state.remainingText)
        assertEquals(0.6f, state.progress, 0.001f)
        assertEquals("01:05", TimerState(totalSeconds = 120, remainingSeconds = 65).remainingText)
    }

    @Test
    fun sinDuracionElAvanceEsCero() {
        assertEquals(0f, TimerState().progress)
        assertEquals("00:00", TimerState().remainingText)
    }
}
