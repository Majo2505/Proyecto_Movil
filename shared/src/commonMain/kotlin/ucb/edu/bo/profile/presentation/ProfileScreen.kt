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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.profile_error_update_notifications
import proyecto.shared.generated.resources.profile_logging_out
import proyecto.shared.generated.resources.profile_logout
import proyecto.shared.generated.resources.profile_notifications
import proyecto.shared.generated.resources.profile_notifications_disabled_desc
import proyecto.shared.generated.resources.profile_notifications_enabled_desc
import proyecto.shared.generated.resources.profile_schedule
import proyecto.shared.generated.resources.profile_schedule_description
import proyecto.shared.generated.resources.profile_signed_in
import proyecto.shared.generated.resources.profile_theme
import proyecto.shared.generated.resources.profile_theme_dark
import proyecto.shared.generated.resources.profile_theme_high_contrast
import proyecto.shared.generated.resources.profile_theme_light
import proyecto.shared.generated.resources.profile_theme_system
import proyecto.shared.generated.resources.profile_title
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
            contentDescription = stringResource(Res.string.profile_title),
            tint = BreakUTheme.colors.onPrimaryContainer,
            modifier = Modifier
                .padding(top = BreakUTheme.spacing.extraLarge)
                .size(96.dp)
                .clip(CircleShape)
                .background(BreakUTheme.colors.primaryContainer),
        )
        Text(state.email?.substringBefore("@") ?: stringResource(Res.string.profile_title), style = MaterialTheme.typography.titleLarge)
        if (state.email != null) {
            Text(state.email, style = MaterialTheme.typography.bodyLarge, color = BreakUTheme.colors.onSurfaceVariant)
        }
        Text(stringResource(Res.string.profile_signed_in), style = MaterialTheme.typography.bodySmall, color = BreakUTheme.colors.onSurfaceVariant)

        BreakUCard {
            Row(
                Modifier.fillMaxWidth().clickable { onEvent(ProfileEvent.OnScheduleClick) }.testTag("profile_schedule"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            ) {
                Icon(Icons.Filled.CalendarMonth, contentDescription = stringResource(Res.string.profile_schedule), tint = BreakUTheme.colors.primary)
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.profile_schedule), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(Res.string.profile_schedule_description),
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
                Icon(Icons.Filled.Notifications, contentDescription = stringResource(Res.string.profile_notifications), tint = BreakUTheme.colors.primary)
                Column(Modifier.weight(1f)) {
                    Text(stringResource(Res.string.profile_notifications), style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (state.notificationsEnabled) stringResource(Res.string.profile_notifications_enabled_desc) else stringResource(Res.string.profile_notifications_disabled_desc),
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
                val displayMsg = if (message == "No se pudo actualizar las notificaciones") {
                    stringResource(Res.string.profile_error_update_notifications)
                } else {
                    message
                }
                Text(
                    displayMsg,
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
            text = if (state.isLoading) stringResource(Res.string.profile_logging_out) else stringResource(Res.string.profile_logout),
            onClick = { onEvent(ProfileEvent.OnLogoutClick) },
            enabled = !state.isLoading,
            modifier = Modifier.padding(top = BreakUTheme.spacing.small, bottom = BreakUTheme.spacing.extraLarge).testTag("profile_logout"),
        )
    }
}

@Composable
private fun ThemeSelector(selected: DsThemeMode, onSelect: (DsThemeMode) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
        Text(stringResource(Res.string.profile_theme), style = MaterialTheme.typography.titleMedium)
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

@Composable
private fun DsThemeMode.label(): String = when (this) {
    DsThemeMode.SYSTEM -> stringResource(Res.string.profile_theme_system)
    DsThemeMode.LIGHT -> stringResource(Res.string.profile_theme_light)
    DsThemeMode.DARK -> stringResource(Res.string.profile_theme_dark)
    DsThemeMode.HIGH_CONTRAST -> stringResource(Res.string.profile_theme_high_contrast)
}
