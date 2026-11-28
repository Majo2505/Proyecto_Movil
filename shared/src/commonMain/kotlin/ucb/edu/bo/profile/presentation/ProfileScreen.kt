package ucb.edu.bo.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.DsThemeMode
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.PrimaryButton

@Composable
fun ProfileScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ProfileEffect.NavigateToLogin -> onNavigateToLogin()
                ProfileEffect.NavigateToSchedule -> onNavigateToSchedule()
            }
        }
    }

    ProfileContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun ProfileContent(state: ProfileState, onEvent: (ProfileEvent) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = BreakUTheme.spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
    ) {
        Icon(
            Icons.Filled.Person,
            contentDescription = null,
            tint = BreakUTheme.colors.onPrimaryContainer,
            modifier = Modifier
                .padding(top = BreakUTheme.spacing.extraLarge)
                .size(96.dp)
                .clip(CircleShape)
                .background(BreakUTheme.colors.primaryContainer),
        )
        Text(state.email?.substringBefore("@") ?: "Perfil", style = MaterialTheme.typography.titleLarge)
        if (state.email != null) {
            Text(state.email, style = MaterialTheme.typography.bodyLarge, color = BreakUTheme.colors.onSurfaceVariant)
        }
        Text("Sesión iniciada", style = MaterialTheme.typography.bodySmall, color = BreakUTheme.colors.onSurfaceVariant)

        BreakUCard {
            Row(
                Modifier.fillMaxWidth().clickable { onEvent(ProfileEvent.OnScheduleClick) }.testTag("profile_schedule"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = BreakUTheme.colors.primary)
                Column(Modifier.weight(1f)) {
                    Text("Mi horario", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Tus clases y brechas de la semana",
                        style = MaterialTheme.typography.bodySmall,
                        color = BreakUTheme.colors.onSurfaceVariant,
                    )
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BreakUTheme.colors.onSurfaceVariant)
            }
        }

        BreakUCard {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            ) {
                Icon(Icons.Filled.Notifications, contentDescription = null, tint = BreakUTheme.colors.primary)
                Column(Modifier.weight(1f)) {
                    Text("Notificaciones", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (state.notificationsEnabled) "Recibirás avisos de brechas y eventos" else "Desactivadas",
                        style = MaterialTheme.typography.bodySmall,
                        color = BreakUTheme.colors.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.notificationsEnabled,
                    onCheckedChange = { onEvent(ProfileEvent.OnNotificationsToggle(it)) },
                    modifier = Modifier.testTag("profile_notifications_switch"),
                    enabled = !state.isUpdatingNotifications,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BreakUTheme.colors.onPrimary,
                        checkedTrackColor = BreakUTheme.colors.primary,
                    ),
                )
            }
            state.notificationsMessage?.let { message ->
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = BreakUTheme.colors.error,
                    modifier = Modifier.padding(top = BreakUTheme.spacing.small),
                )
            }
        }

        BreakUCard {
            ThemeSelector(selected = state.themeMode, onSelect = { onEvent(ProfileEvent.OnThemeSelected(it)) })
        }

        PrimaryButton(
            text = if (state.isLoading) "Cerrando sesión..." else "Cerrar sesión",
            onClick = { onEvent(ProfileEvent.OnLogoutClick) },
            enabled = !state.isLoading,
            modifier = Modifier.padding(top = BreakUTheme.spacing.small, bottom = BreakUTheme.spacing.extraLarge).testTag("profile_logout"),
        )
    }
}

@Composable
private fun ThemeSelector(selected: DsThemeMode, onSelect: (DsThemeMode) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
        Text("Tema", style = MaterialTheme.typography.titleMedium)
        DsThemeMode.entries.forEach { mode ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(selected = mode == selected, onClick = { onSelect(mode) }, role = Role.RadioButton)
                    .testTag("profile_theme_${mode.name.lowercase()}")
                    .padding(vertical = BreakUTheme.spacing.extraSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
            ) {
                RadioButton(
                    selected = mode == selected,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = BreakUTheme.colors.primary,
                        unselectedColor = BreakUTheme.colors.onSurfaceVariant,
                    ),
                )
                Text(mode.label(), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun DsThemeMode.label(): String = when (this) {
    DsThemeMode.SYSTEM -> "Sistema"
    DsThemeMode.LIGHT -> "Claro"
    DsThemeMode.DARK -> "Oscuro"
    DsThemeMode.HIGH_CONTRAST -> "Alto contraste"
}
