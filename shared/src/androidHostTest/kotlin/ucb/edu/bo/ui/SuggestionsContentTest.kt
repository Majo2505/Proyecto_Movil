package ucb.edu.bo.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performClick
import kotlin.test.assertEquals
import org.junit.Test
import ucb.edu.bo.suggestions.presentation.SuggestionsContent
import ucb.edu.bo.suggestions.presentation.SuggestionsEvent
import ucb.edu.bo.suggestions.presentation.SuggestionsState

class SuggestionsContentTest : ComposeContentTest() {

    private val events = mutableListOf<SuggestionsEvent>()

    @Test
    fun tappingDurationChipEmitsOnDurationClickAndSelectsIt() {
        var state by mutableStateOf(SuggestionsState(isLoading = false))
        setAppContent {
            SuggestionsContent(
                state = state,
                onEvent = { event ->
                    events.add(event)
                    if (event is SuggestionsEvent.OnDurationClick) {
                        state = state.copy(maxMinutes = event.minutes)
                    }
                },
            )
        }
        val chip = compose.onNode(hasText("15 min") and isSelectable())

        chip.assertIsNotSelected().performClick()

        chip.assertIsSelected()
        compose.runOnIdle { assertEquals(listOf<SuggestionsEvent>(SuggestionsEvent.OnDurationClick(15)), events) }
    }
}
