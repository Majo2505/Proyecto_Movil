package ucb.edu.bo.social.presentation

import ucb.edu.bo.social.domain.model.SocialActivity

data class SocialState(
    val activities: List<SocialActivity> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

sealed interface SocialEvent {
    data class OnJoinClick(val activityId: Int) : SocialEvent

    data object OnCreateClick : SocialEvent

    data object OnRetry : SocialEvent
}