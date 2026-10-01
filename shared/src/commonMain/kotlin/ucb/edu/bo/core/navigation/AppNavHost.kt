package ucb.edu.bo.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ucb.edu.bo.core.designsystem.components.PlaceholderScreen
import ucb.edu.bo.discover.presentation.DiscoverScreen
import ucb.edu.bo.home.presentation.HomeScreen
import ucb.edu.bo.mood.presentation.MoodScreen
import ucb.edu.bo.places.presentation.PlacesScreen
import ucb.edu.bo.social.presentation.SocialScreen
import ucb.edu.bo.suggestions.presentation.SuggestionsScreen
import ucb.edu.bo.core.designsystem.Category
import androidx.navigation.toRoute

/** Mood es una pantalla de flujo: se oculta la barra inferior. */
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val currentTab = BottomTab.entries.firstOrNull { tab ->
        destination?.hasRoute(tab.route::class) == true ||
            (tab == BottomTab.SUGERENCIAS && destination?.hasRoute(NavRoute.Places::class) == true)
    }
    val showBottomBar = destination != null && !destination.hasRoute(NavRoute.Mood::class)

    Scaffold(
        containerColor = Color.White,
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
            startDestination = NavRoute.Home,
            modifier = Modifier.padding(padding).statusBarsPadding(),
        ) {
            // Cada feature reemplaza su placeholder al implementarse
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
            composable<NavRoute.Profile> { PlaceholderScreen("Perfil") }
        }
    }
}
