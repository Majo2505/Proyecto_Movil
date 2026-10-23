package ucb.edu.bo.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.koin.compose.koinInject
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.discover.presentation.DiscoverScreen
import ucb.edu.bo.home.presentation.HomeScreen
import ucb.edu.bo.mood.presentation.MoodScreen
import ucb.edu.bo.places.presentation.PlacesScreen
import ucb.edu.bo.profile.presentation.ProfileScreen
import ucb.edu.bo.signin.domain.usecase.ObserveCurrentUserUseCase
import ucb.edu.bo.signin.presentation.LoginScreen
import ucb.edu.bo.social.presentation.SocialScreen
import ucb.edu.bo.suggestions.presentation.SuggestionsScreen

/** Mood y Login son pantallas de flujo: se oculta la barra inferior. */
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val observeCurrentUser = koinInject<ObserveCurrentUserUseCase>()
    val startDestination: NavRoute = remember {
        if (observeCurrentUser().value != null) NavRoute.Home else NavRoute.Login
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val currentTab = BottomTab.entries.firstOrNull { tab ->
        destination?.hasRoute(tab.route::class) == true ||
            (tab == BottomTab.SUGERENCIAS && destination?.hasRoute(NavRoute.Places::class) == true)
    }
    val showBottomBar = destination != null &&
        !destination.hasRoute(NavRoute.Mood::class) &&
        !destination.hasRoute(NavRoute.Login::class)

    Scaffold(
        containerColor = BreakUTheme.colors.background,
        bottomBar = {
            if (showBottomBar) {
                BreakUBottomBar(
                    selectedTab = currentTab,
                    onTabClick = { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding).statusBarsPadding(),
        ) {
            composable<NavRoute.Login> {
                LoginScreen(
                    onNavigateToHome = {
                        navController.navigate(NavRoute.Home) {
                            popUpTo(NavRoute.Login) { inclusive = true }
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
                )
            }
            composable<NavRoute.Places> { PlacesScreen() }
            composable<NavRoute.Social> { SocialScreen() }
            composable<NavRoute.Discover> { DiscoverScreen() }
            composable<NavRoute.Profile> {
                ProfileScreen(
                    onNavigateToLogin = {
                        // Vacia todo el historial: despues de cerrar sesion no se puede volver con "atras"
                        navController.navigate(NavRoute.Login) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}