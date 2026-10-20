package ucb.edu.bo.core.domain

/** Categorias de actividad. Solo dominio: los colores viven en core.designsystem. */
enum class Category(val label: String) {
    ESTUDIO("Estudio"),
    RELAX("Relax"),
    SOCIAL("Social"),
    ENERGIA("Energía"),
}