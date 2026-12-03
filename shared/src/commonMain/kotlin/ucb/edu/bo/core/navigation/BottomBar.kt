package ucb.edu.bo.core.navigation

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
enum class BottomTab(val label: String, val icon: ImageVector, val route: NavRoute) {
    INICIO("Inicio", Icons.Filled.Home, NavRoute.Home),
    SUGERENCIAS("Sugerencias", Icons.Filled.Lightbulb, NavRoute.Suggestions()),
    DESCUBRE("Descubre", Icons.Filled.Place, NavRoute.Discover),
    SOCIAL("Social", Icons.Filled.Groups, NavRoute.Social),
    PERFIL("Perfil", Icons.Filled.Person, NavRoute.Profile),
}

@Composable
fun BreakUBottomBar(selectedTab: BottomTab?, onTabClick: (BottomTab) -> Unit) {
    NavigationBar(containerColor = BreakUTheme.colors.surface) {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selectedTab,
                onClick = { onTabClick(tab) },
                modifier = Modifier.testTag("tab_${tab.name.lowercase()}"),
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = {
                    Text(
                        text = tab.label,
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
