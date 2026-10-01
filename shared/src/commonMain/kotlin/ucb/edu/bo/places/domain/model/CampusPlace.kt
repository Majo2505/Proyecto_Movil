package ucb.edu.bo.places.domain.model

import ucb.edu.bo.core.designsystem.Category

/** Actividad asociada a un lugar del campus. */
data class CampusPlace(
    val id: Int,
    val name: String,
    val place: String,
    val minutes: Int,
    val category: Category,
)
