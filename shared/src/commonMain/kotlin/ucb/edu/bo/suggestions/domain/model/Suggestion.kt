package ucb.edu.bo.suggestions.domain.model

import ucb.edu.bo.core.designsystem.Category

data class Suggestion(
    val id: Int,
    val title: String,
    val description: String,
    val place: String,
    val minutes: Int,
    val category: Category,
)
