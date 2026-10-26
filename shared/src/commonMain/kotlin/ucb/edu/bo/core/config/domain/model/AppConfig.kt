package ucb.edu.bo.core.config.domain.model

import ucb.edu.bo.core.domain.Category

/**
 * Modelo de configuración remota para personalizar la experiencia en BreakU.
 */
data class AppConfig(
    val mensajeBienvenida: String = DEFAULT_MENSAJE_BIENVENIDA,
    val mostrarPromo: Boolean = DEFAULT_MOSTRAR_PROMO,
    val maxSugerenciasHome: Int = DEFAULT_MAX_SUGERENCIAS_HOME,
    val categoriaDestacada: String = DEFAULT_CATEGORIA_DESTACADA,
) {
    /**
     * Devuelve la categoría validada existente en la app o null si no existe.
     */
    val categoryDestacadaEnum: Category?
        get() = Category.entries.firstOrNull { it.name.equals(categoriaDestacada, ignoreCase = true) }

    companion object {
        const val DEFAULT_MENSAJE_BIENVENIDA = "Bienvenido a BreakU"
        const val DEFAULT_MOSTRAR_PROMO = false
        const val DEFAULT_MAX_SUGERENCIAS_HOME = 5
        const val DEFAULT_CATEGORIA_DESTACADA = "ESTUDIO"

        val DEFAULT = AppConfig()

        fun sanitize(
            mensajeBienvenida: String?,
            mostrarPromo: Boolean?,
            maxSugerenciasHome: Int?,
            categoriaDestacada: String?,
        ): AppConfig {
            val mensaje = mensajeBienvenida?.takeIf { it.isNotBlank() } ?: DEFAULT_MENSAJE_BIENVENIDA
            val promo = mostrarPromo ?: DEFAULT_MOSTRAR_PROMO
            val maxSugerencias = when {
                maxSugerenciasHome == null || maxSugerenciasHome <= 0 -> DEFAULT_MAX_SUGERENCIAS_HOME
                maxSugerenciasHome > 20 -> 20 // Límite superior razonable
                else -> maxSugerenciasHome
            }
            val catClean = categoriaDestacada?.trim()?.uppercase()
            val categoriaValidada = if (catClean != null && Category.entries.any { it.name == catClean }) {
                catClean
            } else {
                DEFAULT_CATEGORIA_DESTACADA
            }

            return AppConfig(
                mensajeBienvenida = mensaje,
                mostrarPromo = promo,
                maxSugerenciasHome = maxSugerencias,
                categoriaDestacada = categoriaValidada,
            )
        }
    }
}
