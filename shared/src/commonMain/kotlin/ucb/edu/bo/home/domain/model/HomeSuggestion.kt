package ucb.edu.bo.home.domain.model

import ucb.edu.bo.core.designsystem.Category

data class HomeSuggestion(
    val id: Int,
    val title: String,
    val place: String,
    val minutes: Int,
    val category: Category,
)
