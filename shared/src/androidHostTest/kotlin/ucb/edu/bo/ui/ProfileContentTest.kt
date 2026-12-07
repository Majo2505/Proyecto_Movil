package ucb.edu.bo.ui

import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import kotlin.test.assertEquals
import org.junit.Test
import ucb.edu.bo.core.designsystem.DsThemeMode
import ucb.edu.bo.profile.presentation.ProfileContent
import ucb.edu.bo.profile.presentation.ProfileEvent
import ucb.edu.bo.profile.presentation.ProfileState

class ProfileContentTest : ComposeContentTest() {

    private val events = mutableListOf<ProfileEvent>()

    @Test
    fun tappingEachThemeEmitsOnThemeSelected() {
        setAppContent { ProfileContent(state = ProfileState(), onEvent = events::add) }

        listOf("light", "dark", "high_contrast").forEach { theme ->
            compose.onNodeWithTag("profile_theme_$theme").performScrollTo().performClick()
        }

        compose.runOnIdle {
            assertEquals(
                listOf<ProfileEvent>(
                    ProfileEvent.OnThemeSelected(DsThemeMode.LIGHT),
                    ProfileEvent.OnThemeSelected(DsThemeMode.DARK),
                    ProfileEvent.OnThemeSelected(DsThemeMode.HIGH_CONTRAST),
                ),
                events,
            )
        }
    }
}
