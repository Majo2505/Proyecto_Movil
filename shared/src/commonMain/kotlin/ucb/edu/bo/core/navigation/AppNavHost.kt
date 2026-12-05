package ucb.edu.bo.core.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.koin.compose.koinInject
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.discover.presentation.DiscoverScreen
import ucb.edu.bo.discover.presentation.EventDetailScreen
import ucb.edu.bo.home.presentation.HomeScreen
import ucb.edu.bo.mood.presentation.MoodScreen
import ucb.edu.bo.places.presentation.PlacesScreen
import ucb.edu.bo.profile.presentation.ProfileScreen
import ucb.edu.bo.schedule.presentation.ScheduleScreen
import ucb.edu.bo.signin.domain.usecase.ObserveCurrentUserUseCase
import ucb.edu.bo.signin.presentation.LoginScreen
import ucb.edu.bo.social.presentation.SocialScreen
import ucb.edu.bo.suggestions.presentation.SuggestionsScreen
import ucb.edu.bo.suggestions.presentation.TimerScreen
import ucb.edu.bo.register.presentation.RegisterScreen
private fun BottomTab.matches(destination: NavDestination?): Boolean {
    if (destination == null) return false
    if (destination.hasRoute(route::class)) return true
    return when (this) {
        BottomTab.INICIO -> destination.hasRoute(NavRoute.Schedule::class)
        BottomTab.SUGERENCIAS -> destination.hasRoute(NavRoute.Places::class)
        BottomTab.DESCUBRE -> destination.hasRoute(NavRoute.EventDetail::class)
        else -> false
    }
}

private fun NavDestination.isBottomTab(): Boolean {
    return BottomTab.entries.any {
        hasRoute(it.route::class)
    }
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val observeCurrentUser = koinInject<ObserveCurrentUserUseCase>()
    val startDestination: NavRoute = remember {
        if (observeCurrentUser().value != null) NavRoute.Home else NavRoute.Login
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val currentTab = BottomTab.entries.firstOrNull { it.matches(destination) }
    val showBottomBar = destination != null &&
            !destination.hasRoute(NavRoute.Mood::class) &&
            !destination.hasRoute(NavRoute.Login::class) &&
            !destination.hasRoute(NavRoute.Register::class) &&
            !destination.hasRoute(NavRoute.Timer::class)

    Scaffold(
        containerColor = BreakUTheme.colors.background,
        bottomBar = {
            if (showBottomBar) {
                BreakUBottomBar(
                    selectedTab = currentTab,
                    onTabClick = { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(NavRoute.Home) { saveState = true }
                            launchSingleTop = true
                            restoreState = tab != BottomTab.INICIO
                        }
                    },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding),
            enterTransition = {
                when {
                    initialState.destination.hasRoute(NavRoute.Login::class) &&
                            targetState.destination.hasRoute(NavRoute.Home::class) -> {
                        fadeIn(tween(400)) +
                                scaleIn(
                                    initialScale = 0.95f,
                                    animationSpec = tween(400)
                                )
                    }

                    initialState.destination.isBottomTab() &&
                            targetState.destination.isBottomTab() -> {
                        fadeIn(tween(200))
                    }

                    else -> {
                        slideInHorizontally(
                            initialOffsetX = { it },
                            animationSpec = tween(400)
                        ) + fadeIn(tween(400))
                    }
                }
            },

            exitTransition = {
                when {
                    initialState.destination.hasRoute(NavRoute.Login::class) &&
                            targetState.destination.hasRoute(NavRoute.Home::class) -> {
                        fadeOut(tween(400))
                    }

                    initialState.destination.isBottomTab() &&
                            targetState.destination.isBottomTab() -> {
                        fadeOut(tween(200))
                    }

                    else -> {
                        slideOutHorizontally(
                            targetOffsetX = { -it / 3 },
                            animationSpec = tween(400)
                        ) + fadeOut(tween(400))
                    }
                }
            },

            popEnterTransition = {
                if (
                    initialState.destination.isBottomTab() &&
                    targetState.destination.isBottomTab()
                ) {
                    fadeIn(tween(200))
                } else {
                    slideInHorizontally(
                        initialOffsetX = { -it / 3 },
                        animationSpec = tween(400)
                    ) + fadeIn(tween(400))
                }
            },

            popExitTransition = {
                if (
                    initialState.destination.isBottomTab() &&
                    targetState.destination.isBottomTab()
                ) {
                    fadeOut(tween(200))
                } else {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = tween(400)
                    ) + fadeOut(tween(400))
                }
            },
        ) {
            composable<NavRoute.Login> {
                LoginScreen(
                    onNavigateToHome = {
                        navController.navigate(NavRoute.Home) {
                            popUpTo(NavRoute.Login) {
                                inclusive = true
                            }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(NavRoute.Register)
                    },
                )
            }

            composable<NavRoute.Register> {
                RegisterScreen(
                    onNavigateToLogin = {
                        navController.popBackStack()
                    },
                    onNavigateToHome = {
                        navController.navigate(NavRoute.Home) {
                            popUpTo(NavRoute.Login) {
                                inclusive = true
                            }
                        }
                    },
                )
            }
            composable<NavRoute.Home> {
                HomeScreen(
                    onNavigateToMood = { navController.navigate(NavRoute.Mood) },
                    onNavigateToSuggestions = { category ->
                        navController.navigate(NavRoute.Suggestions(category?.name))
                    },
                    onNavigateToSchedule = { navController.navigate(NavRoute.Schedule) },
                )
            }
            composable<NavRoute.Mood> {
                MoodScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToSuggestions = { category ->
                        navController.navigate(NavRoute.Suggestions(category.name))
                    },
                )
            }
            composable<NavRoute.Suggestions> { entry ->
                val route = entry.toRoute<NavRoute.Suggestions>()
                SuggestionsScreen(
                    initialCategory = route.category?.let { name -> Category.entries.firstOrNull { it.name == name } },
                    onNavigateToPlaces = { navController.navigate(NavRoute.Places) },
                    onNavigateToTimer = { id -> navController.navigate(NavRoute.Timer(id)) },
                )
            }
            composable<NavRoute.Timer> { entry ->
                val route = entry.toRoute<NavRoute.Timer>()
                TimerScreen(
                    suggestionId = route.suggestionId,
                    onNavigateBack = { navController.popBackStack() },
                )
            }
            composable<NavRoute.Places> { PlacesScreen() }
            composable<NavRoute.Social> { SocialScreen() }
            composable<NavRoute.Discover> {
                DiscoverScreen(onNavigateToDetail = { id -> navController.navigate(NavRoute.EventDetail(id)) })
            }
            composable<NavRoute.EventDetail> { entry ->
                val route = entry.toRoute<NavRoute.EventDetail>()
                EventDetailScreen(
                    eventId = route.eventId,
                    onNavigateBack = { navController.popBackStack() },
                )
            }
            composable<NavRoute.Schedule> {
                ScheduleScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable<NavRoute.Profile> {
                ProfileScreen(
                    onNavigateToLogin = {
                        navController.navigate(NavRoute.Login) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    },
                    onNavigateToSchedule = { navController.navigate(NavRoute.Schedule) },
                )
            }
        }
    }
}
