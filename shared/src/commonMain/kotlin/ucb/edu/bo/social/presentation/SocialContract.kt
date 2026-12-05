package ucb.edu.bo.social.presentation

import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.social.domain.model.SocialActivity
import ucb.edu.bo.social.domain.usecase.CreateActivityUseCase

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
) {
    val errorField: ActivityField?
        get() {
            if (error == null) return null
            val duration = minutes.trim().toIntOrNull()
            val range = CreateActivityUseCase.MIN_MINUTES..CreateActivityUseCase.MAX_MINUTES
            return when {
                title.isBlank() -> ActivityField.TITLE
                place.isBlank() -> ActivityField.PLACE
                duration == null || duration !in range -> ActivityField.MINUTES
                else -> null
            }
        }
}

enum class ActivityField { TITLE, PLACE, MINUTES }

sealed interface SocialEvent {
    data class OnJoinClick(val activityId: Int) : SocialEvent

    data object OnCreateClick : SocialEvent

    data class OnFormChange(val form: ActivityForm) : SocialEvent

    data object OnFormDismiss : SocialEvent

    data object OnFormSave : SocialEvent

    data object OnRetry : SocialEvent
}
