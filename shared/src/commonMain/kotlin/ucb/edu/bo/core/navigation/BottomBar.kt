package ucb.edu.bo.core.navigation

import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.StringResource
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.navigation_home
import proyecto.shared.generated.resources.navigation_suggestions
import proyecto.shared.generated.resources.navigation_discover
import proyecto.shared.generated.resources.navigation_social
import proyecto.shared.generated.resources.navigation_profile
import ucb.edu.bo.core.designsystem.BreakUTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.style.TextOverflow

/** Tab de la barra inferior. */
enum class BottomTab(val label: StringResource, val icon: ImageVector, val route: NavRoute) {
    INICIO(Res.string.navigation_home, Icons.Filled.Home, NavRoute.Home),
    SUGERENCIAS(Res.string.navigation_suggestions, Icons.Filled.Lightbulb, NavRoute.Suggestions()),
    DESCUBRE(Res.string.navigation_discover, Icons.Filled.Place, NavRoute.Discover),
    SOCIAL(Res.string.navigation_social, Icons.Filled.Groups, NavRoute.Social),
    PERFIL(Res.string.navigation_profile, Icons.Filled.Person, NavRoute.Profile),
}

@Composable
fun BreakUBottomBar(selectedTab: BottomTab?, onTabClick: (BottomTab) -> Unit) {
    NavigationBar(containerColor = BreakUTheme.colors.surface) {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selectedTab,
                onClick = { onTabClick(tab) },
                modifier = Modifier.testTag("tab_${tab.name.lowercase()}"),
                icon = { Icon(tab.icon, contentDescription = stringResource(tab.label)) },
                label = {
                    Text(
                        text = stringResource(tab.label),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BreakUTheme.colors.primary,
                    selectedTextColor = BreakUTheme.colors.primary,
                    indicatorColor = BreakUTheme.colors.navIndicator,
                    unselectedIconColor = BreakUTheme.colors.onSurfaceVariant,
                    unselectedTextColor = BreakUTheme.colors.onSurfaceVariant,
                ),
            )
        }
    }
}
