package ucb.edu.bo.social.presentation

import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.social.domain.model.SocialActivity

data class SocialState(
    val activities: List<SocialActivity> = emptyList(),
    val isLoading: Boolean = true,
    val isOffline: Boolean = false,
    val error: String? = null,
    val form: ActivityForm? = null,
)

data class ActivityForm(
    val title: String = "",
    val description: String = "",
    val place: String = "",
    val minutes: String = "30",
    val category: Category = Category.SOCIAL,
    val error: String? = null,
    val isSaving: Boolean = false,
)

sealed interface SocialEvent {
    data class OnJoinClick(val activityId: Int) : SocialEvent

    data object OnCreateClick : SocialEvent

    data class OnFormChange(val form: ActivityForm) : SocialEvent

    data object OnFormDismiss : SocialEvent

    data object OnFormSave : SocialEvent

    data object OnRetry : SocialEvent
}
