package ucb.edu.bo.profile.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import proyecto.shared.generated.resources.common_cancel
import proyecto.shared.generated.resources.profile_preferences
import proyecto.shared.generated.resources.profile_appearance
import proyecto.shared.generated.resources.profile_account
import proyecto.shared.generated.resources.profile_logout_confirm_title
import proyecto.shared.generated.resources.profile_logout_confirm_message
import ucb.edu.bo.core.designsystem.components.SectionHeader
import ucb.edu.bo.core.designsystem.components.BrandHeader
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
import proyecto.shared.generated.resources.profile_language
import proyecto.shared.generated.resources.profile_language_english
import proyecto.shared.generated.resources.profile_language_spanish
import proyecto.shared.generated.resources.profile_language_system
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
import ucb.edu.bo.core.localization.AppLanguage
import ucb.edu.bo.core.designsystem.HighContrastBreakUColors
import ucb.edu.bo.core.designsystem.palette
import ucb.edu.bo.core.domain.Category
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity

private const val LargeFontScale = 1.3f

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
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BreakUTheme.spacing.large)
            .padding(bottom = BreakUTheme.spacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
    ) {
        BrandHeader()

        Text(
            stringResource(Res.string.profile_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        ProfileIdentityCard(state)

        SectionHeader(stringResource(Res.string.profile_preferences))

        BreakUCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { onEvent(ProfileEvent.OnScheduleClick) }
                    .testTag("profile_schedule"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            ) {
                RowIcon(Icons.Filled.CalendarMonth, Category.ESTUDIO)

                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(Res.string.profile_schedule),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        stringResource(Res.string.profile_schedule_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = BreakUTheme.colors.onSurfaceVariant,
                    )
                }

                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = BreakUTheme.colors.onSurfaceVariant,
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = BreakUTheme.spacing.medium),
                color = BreakUTheme.colors.cardBorder,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
            ) {
                RowIcon(Icons.Filled.Notifications, Category.SOCIAL)

                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(Res.string.profile_notifications),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        if (state.notificationsEnabled)
                            stringResource(Res.string.profile_notifications_enabled_desc)
                        else
                            stringResource(Res.string.profile_notifications_disabled_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = BreakUTheme.colors.onSurfaceVariant,
                    )
                }

                Switch(
                    checked = state.notificationsEnabled,
                    onCheckedChange = {
                        onEvent(ProfileEvent.OnNotificationsToggle(it))
                    },
                    modifier = Modifier.testTag("profile_notifications_switch"),
                    enabled = !state.isUpdatingNotifications,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BreakUTheme.colors.onPrimary,
                        checkedTrackColor = BreakUTheme.colors.primary,
                    ),
                )
            }

            state.notificationsMessage?.let {
                Text(
                    stringResource(Res.string.profile_error_update_notifications),
                    style = MaterialTheme.typography.bodySmall,
                    color = BreakUTheme.colors.error,
                    modifier = Modifier.padding(top = BreakUTheme.spacing.small),
                )
            }
        }

        SectionHeader(stringResource(Res.string.profile_appearance))

        BreakUCard {
            ThemeSelector(
                selected = state.themeMode,
                onSelect = { onEvent(ProfileEvent.OnThemeSelected(it)) },
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = BreakUTheme.spacing.medium),
                color = BreakUTheme.colors.cardBorder,
            )

            LanguageSelector(
                selected = state.language,
                onSelect = { onEvent(ProfileEvent.OnLanguageSelected(it)) },
            )
        }

        SectionHeader(stringResource(Res.string.profile_account))

        val logoutColor = if (BreakUTheme.colors == HighContrastBreakUColors) {
            BreakUTheme.colors.onBackground
        } else {
            BreakUTheme.colors.error
        }

        OutlinedButton(
            onClick = { showLogoutDialog = true },
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("profile_logout"),
            shape = RoundedCornerShape(BreakUTheme.radius.medium),
            border = BorderStroke(1.dp, logoutColor),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = logoutColor,
            ),
        ) {
            Text(
                if (state.isLoading)
                    stringResource(Res.string.profile_logging_out)
                else
                    stringResource(Res.string.profile_logout),
            )
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(stringResource(Res.string.profile_logout_confirm_title))
            },
            text = {
                Text(stringResource(Res.string.profile_logout_confirm_message))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onEvent(ProfileEvent.OnLogoutClick)
                    },
                    enabled = !state.isLoading,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = BreakUTheme.colors.error,
                    ),
                ) {
                    Text(stringResource(Res.string.profile_logout))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(Res.string.common_cancel))
                }
            },
        )
    }
}

@Composable
private fun ProfileIdentityCard(state: ProfileState) {
    val parts = state.email
        ?.substringBefore("@")
        ?.split('.', '_', '-', ' ')
        .orEmpty()
        .filter { it.isNotBlank() }

    val displayName = parts.joinToString(" ") {
        it.replaceFirstChar { char -> char.uppercase() }
    }

    val initials = parts.take(2)
        .mapNotNull { it.firstOrNull()?.uppercase() }
        .joinToString("")

    BreakUCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = BreakUTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
        ) {
            val ringColor = if (BreakUTheme.colors == HighContrastBreakUColors) {
                BreakUTheme.colors.onBackground
            } else {
                Category.SOCIAL.palette.accent
            }

            Box(
                modifier = Modifier
                    .size(88.dp)
                    .border(3.dp, ringColor, CircleShape)
                    .padding(BreakUTheme.spacing.extraSmall + 2.dp)
                    .clip(CircleShape)
                    .background(BreakUTheme.colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                if (initials.isNotBlank()) {
                    Text(
                        initials,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = BreakUTheme.colors.onPrimaryContainer,
                    )
                } else {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = BreakUTheme.colors.onPrimaryContainer,
                    )
                }
            }

            Text(
                displayName.ifBlank { stringResource(Res.string.profile_title) },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )

            state.email?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BreakUTheme.colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            if (state.email != null) {
                SignedInStatus()
            }
        }
    }
}

private data class AccentColors(
    val container: Color,
    val content: Color,
    val border: Color,
)

@Composable
private fun accentColors(category: Category): AccentColors {
    val colors = BreakUTheme.colors
    val palette = category.palette
    return if (colors == HighContrastBreakUColors) {
        AccentColors(colors.background, colors.onBackground, colors.outline)
    } else {
        AccentColors(palette.iconContainer, palette.onContainer, Color.Transparent)
    }
}

@Composable
private fun RowIcon(icon: ImageVector, category: Category) {
    val colors = accentColors(category)
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(colors.container, CircleShape)
            .border(1.dp, colors.border, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = colors.content, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SignedInStatus() {
    val colors = accentColors(Category.ENERGIA)
    val shape = RoundedCornerShape(BreakUTheme.radius.pill)
    Row(
        modifier = Modifier
            .background(colors.container, shape)
            .border(1.dp, colors.border, shape)
            .padding(horizontal = BreakUTheme.spacing.medium, vertical = BreakUTheme.spacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
    ) {
        Box(Modifier.size(8.dp).background(colors.content, CircleShape))
        Text(
            stringResource(Res.string.profile_signed_in),
            style = MaterialTheme.typography.labelMedium,
            color = colors.content,
        )
    }
}

@Composable
private fun ThemeSelector(
    selected: DsThemeMode,
    onSelect: (DsThemeMode) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
    ) {
        Text(
            stringResource(Res.string.profile_theme),
            style = MaterialTheme.typography.titleMedium,
        )

        val perRow = if (LocalDensity.current.fontScale > LargeFontScale) 2 else DsThemeMode.entries.size

        DsThemeMode.entries.chunked(perRow).forEach { modes ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
            ) {
                modes.forEach { mode ->
                    ThemeOption(
                        mode = mode,
                        selected = mode == selected,
                        onClick = {
                            if (mode != selected) onSelect(mode)
                        },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeOption(
    mode: DsThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(BreakUTheme.radius.medium)

    val icon = when (mode) {
        DsThemeMode.SYSTEM -> Icons.Filled.Settings
        DsThemeMode.LIGHT -> Icons.Filled.LightMode
        DsThemeMode.DARK -> Icons.Filled.DarkMode
        DsThemeMode.HIGH_CONTRAST -> Icons.Filled.Contrast
    }

    androidx.compose.material3.Surface(
        modifier = modifier
            .heightIn(min = 100.dp)
            .clip(shape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .testTag("profile_theme_${mode.name.lowercase()}"),
        shape = shape,
        color = if (selected)
            BreakUTheme.colors.primaryContainer
        else
            BreakUTheme.colors.surface,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected)
                BreakUTheme.colors.primary
            else
                BreakUTheme.colors.cardBorder,
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = BreakUTheme.spacing.extraSmall, vertical = BreakUTheme.spacing.small),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected)
                    BreakUTheme.colors.onPrimaryContainer
                else
                    BreakUTheme.colors.primary,
                modifier = Modifier.size(24.dp),
            )

            Text(
                mode.label(),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected)
                    BreakUTheme.colors.onPrimaryContainer
                else
                    BreakUTheme.colors.onSurface,
                textAlign = TextAlign.Center,
            )

            if (selected) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = BreakUTheme.colors.primary,
                    modifier = Modifier.size(18.dp),
                )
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

@Composable
private fun LanguageSelector(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
    ) {
        Text(
            stringResource(Res.string.profile_language),
            style = MaterialTheme.typography.titleMedium,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
        ) {
            AppLanguage.entries.forEach { language ->
                LanguageOption(
                    language = language,
                    selected = language == selected,
                    onClick = {
                        if (language != selected) onSelect(language)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LanguageOption(
    language: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(BreakUTheme.radius.medium)

    androidx.compose.material3.Surface(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(shape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .testTag("profile_language_${language.name.lowercase()}"),
        shape = shape,
        color = if (selected)
            BreakUTheme.colors.primaryContainer
        else
            BreakUTheme.colors.surface,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected)
                BreakUTheme.colors.primary
            else
                BreakUTheme.colors.cardBorder,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(BreakUTheme.spacing.small),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                language.label(),
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected)
                    BreakUTheme.colors.onPrimaryContainer
                else
                    BreakUTheme.colors.onSurface,
                textAlign = TextAlign.Center,
            )

            if (selected) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = BreakUTheme.colors.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun AppLanguage.label(): String = when (this) {
    AppLanguage.SYSTEM -> stringResource(Res.string.profile_language_system)
    AppLanguage.SPANISH -> stringResource(Res.string.profile_language_spanish)
    AppLanguage.ENGLISH -> stringResource(Res.string.profile_language_english)
}
