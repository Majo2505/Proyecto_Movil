package ucb.edu.bo.core.navigation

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import ucb.edu.bo.core.designsystem.ColorMarca
import ucb.edu.bo.core.designsystem.EstudioClaro
import ucb.edu.bo.core.designsystem.NeutroMedio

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
    NavigationBar(containerColor = Color.White) {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selectedTab,
                onClick = { onTabClick(tab) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ColorMarca,
                    selectedTextColor = ColorMarca,
                    indicatorColor = EstudioClaro,
                    unselectedIconColor = NeutroMedio,
                    unselectedTextColor = NeutroMedio,
                ),
            )
        }
    }
}
