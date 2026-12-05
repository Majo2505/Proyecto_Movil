package ucb.edu.bo.core.navigation

import kotlinx.serialization.Serializable

sealed interface NavRoute {
    @Serializable data object Login : NavRoute

    @Serializable data object Register : NavRoute

    @Serializable data object Home : NavRoute

    @Serializable data object Mood : NavRoute

    @Serializable data class Suggestions(val category: String? = null) : NavRoute

    @Serializable data class Timer(val suggestionId: Int) : NavRoute

    @Serializable data object Places : NavRoute

    @Serializable data object Social : NavRoute

    @Serializable data object Discover : NavRoute

    @Serializable data class EventDetail(val eventId: Int) : NavRoute

    @Serializable data object Schedule : NavRoute

    @Serializable data object Profile : NavRoute
}
