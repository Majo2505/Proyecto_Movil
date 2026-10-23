package ucb.edu.bo.core.navigation

import kotlinx.serialization.Serializable

/** Rutas tipadas de la app. */
sealed interface NavRoute {
    @Serializable data object Login : NavRoute

    @Serializable data object Home : NavRoute

    @Serializable data object Mood : NavRoute

    /** [category] es el nombre del enum Category elegido en Mood (null = sin filtro). */
    @Serializable data class Suggestions(val category: String? = null) : NavRoute

    @Serializable data object Places : NavRoute

    @Serializable data object Social : NavRoute

    @Serializable data object Discover : NavRoute

    @Serializable data object Profile : NavRoute
}