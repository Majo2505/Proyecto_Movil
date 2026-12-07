package ucb.edu.bo.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import kotlin.test.assertEquals
import org.junit.Test
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.presentation.SocialContent
import ucb.edu.bo.social.presentation.SocialEvent
import ucb.edu.bo.social.presentation.SocialState

class SocialContentTest : ComposeContentTest() {

    private val events = mutableListOf<SocialEvent>()

    private val activity = SocialActivity(
        id = 7,
        title = "Ajedrez en el patio",
        description = "Partidas rápidas",
        place = "Patio central",
        minutes = 30,
        people = 3,
        category = Category.SOCIAL,
    )

    @Test
    fun joinButtonEmitsOnJoinClickAndShowsJoined() {
        var state by mutableStateOf(SocialState(activities = listOf(activity), isLoading = false))
        setAppContent {
            SocialContent(
                state = state,
                onEvent = { event ->
                    events.add(event)
                    if (event is SocialEvent.OnJoinClick) {
                        state = state.copy(activities = listOf(activity.copy(joined = true)))
                    }
                },
            )
        }

        compose.onNodeWithTag("social_join_7").assertTextEquals("Unirse").performClick()

        compose.onNodeWithTag("social_join_7").assertTextEquals("Unido")
        compose.runOnIdle { assertEquals(listOf<SocialEvent>(SocialEvent.OnJoinClick(7)), events) }
    }
}
