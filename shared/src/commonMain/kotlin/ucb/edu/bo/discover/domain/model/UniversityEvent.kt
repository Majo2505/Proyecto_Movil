package ucb.edu.bo.discover.domain.model

import ucb.edu.bo.core.domain.Category

enum class EventTab(val label: String) {
    HOY("Hoy"),
    ESTA_SEMANA("Esta semana"),
    CLUBS("Clubs"),
}

data class UniversityEvent(
    val id: Int,
    val title: String,
    val time: String,
    val place: String,
    val category: Category,
    val tab: EventTab,
    val description: String = "",
    val imageUrl: String = "",
)
