package ucb.edu.bo.mood.domain.model

import ucb.edu.bo.core.designsystem.Category

/** Estado de ánimo y la categoría de descanso que sugiere. */
enum class Mood(val label: String, val category: Category) {
    CANSADO("Cansado", Category.RELAX),
    ENFOCADO("Enfocado", Category.ESTUDIO),
    ENERGETICO("Energético", Category.SOCIAL),
    SOCIAL("Social", Category.ENERGIA),
}
