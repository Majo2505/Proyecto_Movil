package ucb.edu.bo.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import proyecto.shared.generated.resources.Res
import proyecto.shared.generated.resources.home_add_classes_description
import proyecto.shared.generated.resources.home_add_schedule
import proyecto.shared.generated.resources.home_choose_mood
import proyecto.shared.generated.resources.home_class_ends
import proyecto.shared.generated.resources.home_current_gap
import proyecto.shared.generated.resources.home_day_finished
import proyecto.shared.generated.resources.home_empty_suggestions
import proyecto.shared.generated.resources.home_enjoy_free_time
import proyecto.shared.generated.resources.home_error_load_info
import proyecto.shared.generated.resources.home_error_load_schedule
import proyecto.shared.generated.resources.home_free_minutes
import proyecto.shared.generated.resources.home_in_class
import proyecto.shared.generated.resources.home_mood_change
import proyecto.shared.generated.resources.home_mood_msg_energetic
import proyecto.shared.generated.resources.home_mood_msg_focused
import proyecto.shared.generated.resources.home_mood_msg_social
import proyecto.shared.generated.resources.home_mood_msg_tired
import proyecto.shared.generated.resources.home_mood_recommended_title
import proyecto.shared.generated.resources.home_mood_title
import proyecto.shared.generated.resources.home_next_class
import proyecto.shared.generated.resources.home_no_classes
import proyecto.shared.generated.resources.home_promo_description
import proyecto.shared.generated.resources.home_promo_title
import proyecto.shared.generated.resources.home_schedule
import proyecto.shared.generated.resources.home_see_all
import proyecto.shared.generated.resources.home_suggestions_title
import proyecto.shared.generated.resources.home_today
import proyecto.shared.generated.resources.home_view_schedule
import proyecto.shared.generated.resources.home_welcome_message
import proyecto.shared.generated.resources.mood_energetic
import proyecto.shared.generated.resources.mood_focused
import proyecto.shared.generated.resources.mood_social
import proyecto.shared.generated.resources.mood_tired
import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.components.ActivityRow
import ucb.edu.bo.core.designsystem.components.BrandCard
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.CategoryChip
import ucb.edu.bo.core.designsystem.components.CircularPercent
import ucb.edu.bo.core.designsystem.components.EmptyView
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.OfflineBanner
import ucb.edu.bo.core.designsystem.components.ScreenTitle
import ucb.edu.bo.core.designsystem.components.SectionHeader
import ucb.edu.bo.core.designsystem.iconContainer
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.mood.domain.model.Mood
import ucb.edu.bo.schedule.domain.model.ScheduleStatus
import ucb.edu.bo.suggestions.presentation.localized

internal val knownLegacyWelcomeMessages = setOf(
    "",
    AppConfig.DEFAULT_MENSAJE_BIENVENIDA.trim().uppercase(),
    "HOLA ESTAS EN BREAKU! DISFRITA TU TIEMPO LIBRE",
    "HOLA ESTAS EN BREAKU! DISFRITA TU TIEEMPO LIBRE",
    "HOLA ESTÁS EN BREAKU! DISFRUTA TU TIEMPO LIBRE",
    "HOLA ESTAS EN BREAKU! DISFRUTA TU TIEMPO LIBRE",
    "¡HOLA! ESTÁS EN BREAKU. DISFRUTA TU TIEMPO LIBRE.",
    "¡HOLA! ESTAS EN BREAKU. DISFRUTA TU TIEMPO LIBRE.",
)

internal fun shouldShowDefaultWelcomeMessage(message: String): Boolean {
    return message.trim().uppercase() in knownLegacyWelcomeMessages
}

private val Mood.icon: ImageVector
    get() = when (this) {
        Mood.CANSADO -> Icons.Filled.Bedtime
        Mood.ENFOCADO -> Icons.AutoMirrored.Filled.MenuBook
        Mood.ENERGETICO -> Icons.Filled.Bolt
        Mood.SOCIAL -> Icons.Filled.Groups
    }

private val Mood.labelResource: StringResource
    get() = when (this) {
        Mood.CANSADO -> Res.string.mood_tired
        Mood.ENFOCADO -> Res.string.mood_focused
        Mood.ENERGETICO -> Res.string.mood_energetic
        Mood.SOCIAL -> Res.string.mood_social
    }

@Composable
fun HomeScreen(
    onNavigateToMood: () -> Unit,
    onNavigateToSuggestions: (Category?) -> Unit,
    onNavigateToSchedule: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToMood -> onNavigateToMood()
                is HomeEffect.NavigateToSuggestions -> onNavigateToSuggestions(effect.category)
                HomeEffect.NavigateToSchedule -> onNavigateToSchedule()
            }
        }
    }

    HomeContent(state = state, onEvent = viewModel::emitEvent)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeContent(state: HomeState, onEvent: (HomeEvent) -> Unit) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenTitle("BreakU")
        val welcomeText = if (shouldShowDefaultWelcomeMessage(state.appConfig.mensajeBienvenida)) {
            stringResource(Res.string.home_welcome_message)
        } else {
            state.appConfig.mensajeBienvenida
        }
        Text(
            text = welcomeText,
            style = MaterialTheme.typography.bodyMedium,
            color = BreakUTheme.colors.onSurfaceVariant,
        )
        if (state.isOffline) OfflineBanner()

        when {
            state.isLoading -> LoadingView()
            state.error != null -> {
                val errorMessage = when (state.error) {
                    "ERROR_LOAD_SCHEDULE", "No se pudo cargar tu horario" -> stringResource(Res.string.home_error_load_schedule)
                    "ERROR_LOAD_INFO", "No se pudo cargar la información" -> stringResource(Res.string.home_error_load_info)
                    else -> state.error
                }
                ErrorView(errorMessage, onRetry = { onEvent(HomeEvent.OnRetry) })
            }
            else -> {
                state.status?.let { StatusCard(it, onCalendarClick = { onEvent(HomeEvent.OnCalendarClick) }) }

                if (state.appConfig.mostrarPromo) {
                    PromoCard()
                }

                Spacer(Modifier.height(4.dp))

                val currentMood = state.currentMood
                if (currentMood != null) {
                    MoodPersonalizationCard(mood = currentMood, onMoodClick = { onEvent(HomeEvent.OnMoodClick) })
                }

                Text(stringResource(Res.string.home_mood_title), style = MaterialTheme.typography.titleMedium)
                val destacada = state.appConfig.categoryDestacadaEnum
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Category.entries.forEach { category ->
                        CategoryChip(
                            category = category,
                            selected = destacada == category,
                            onClick = { onEvent(HomeEvent.OnCategoryClick(category)) },
                        )
                    }
                }

                if (currentMood == null) {
                    OutlinedButton(
                        onClick = { onEvent(HomeEvent.OnMoodClick) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    ) {
                        Text(
                            stringResource(Res.string.home_choose_mood),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                val visibleSuggestions = state.suggestions.take(state.appConfig.maxSugerenciasHome)
                if (visibleSuggestions.isEmpty()) {
                    SectionHeader(
                        stringResource(Res.string.home_suggestions_title),
                        actionText = stringResource(Res.string.home_see_all),
                        onAction = { onEvent(HomeEvent.OnSeeAllClick) },
                    )
                    EmptyView(stringResource(Res.string.home_empty_suggestions))
                } else {
                    val targetCategory = currentMood?.category
                    val recommended = if (targetCategory != null) {
                        visibleSuggestions.filter { it.category == targetCategory }
                    } else {
                        emptyList()
                    }
                    val others = if (targetCategory != null) {
                        visibleSuggestions.filter { it.category != targetCategory }
                    } else {
                        visibleSuggestions
                    }

                    if (recommended.isNotEmpty()) {
                        SectionHeader(
                            stringResource(Res.string.home_mood_recommended_title),
                            actionText = stringResource(Res.string.home_see_all),
                            onAction = { onEvent(HomeEvent.OnSeeAllClick) },
                        )
                        recommended.forEach { raw ->
                            val s = raw.localized()
                            ActivityRow(title = s.title, place = s.place, minutes = s.minutes, category = s.category)
                        }
                    }

                    if (others.isNotEmpty()) {
                        SectionHeader(
                            stringResource(Res.string.home_suggestions_title),
                            actionText = if (recommended.isEmpty()) stringResource(Res.string.home_see_all) else null,
                            onAction = { onEvent(HomeEvent.OnSeeAllClick) },
                        )
                        others.forEach { raw ->
                            val s = raw.localized()
                            ActivityRow(title = s.title, place = s.place, minutes = s.minutes, category = s.category)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MoodPersonalizationCard(mood: Mood, onMoodClick: () -> Unit) {
    val category = mood.category
    val message = when (mood) {
        Mood.CANSADO -> stringResource(Res.string.home_mood_msg_tired)
        Mood.ENFOCADO -> stringResource(Res.string.home_mood_msg_focused)
        Mood.ENERGETICO -> stringResource(Res.string.home_mood_msg_energetic)
        Mood.SOCIAL -> stringResource(Res.string.home_mood_msg_social)
    }

    BreakUCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(category.iconContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = mood.icon,
                    contentDescription = null,
                    tint = category.accent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall)) {
                Text(
                    text = stringResource(mood.labelResource),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BreakUTheme.colors.onSurface,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = BreakUTheme.colors.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onMoodClick,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(
                stringResource(Res.string.home_mood_change),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun PromoCard() {
    BrandCard {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(Res.string.home_promo_title),
                style = MaterialTheme.typography.titleMedium,
                color = BreakUTheme.colors.onPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(Res.string.home_promo_description),
                style = MaterialTheme.typography.bodySmall,
                color = BreakUTheme.colors.onPrimary.copy(alpha = 0.9f),
            )
        }
    }
}

@Composable
private fun StatusCard(status: ScheduleStatus, onCalendarClick: () -> Unit) {
    val (label, title, detail) = when (status) {
        is ScheduleStatus.Gap -> Triple(
            stringResource(Res.string.home_current_gap),
            stringResource(Res.string.home_free_minutes, status.freeMinutes),
            stringResource(Res.string.home_next_class, status.nextClass, status.nextClassTime),
        )
        is ScheduleStatus.InClass -> Triple(
            stringResource(Res.string.home_in_class),
            status.className,
            stringResource(Res.string.home_class_ends, status.endsAt, status.minutesLeft),
        )
        ScheduleStatus.DayFinished -> Triple(
            stringResource(Res.string.home_today),
            stringResource(Res.string.home_day_finished),
            stringResource(Res.string.home_enjoy_free_time),
        )
        ScheduleStatus.NoClasses -> Triple(
            stringResource(Res.string.home_schedule),
            stringResource(Res.string.home_no_classes),
            stringResource(Res.string.home_add_classes_description),
        )
    }
    val muted = BreakUTheme.colors.onPrimary.copy(alpha = 0.8f)

    BrandCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label, style = MaterialTheme.typography.bodySmall, color = muted)
                Text(title, style = if (status is ScheduleStatus.Gap) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleLarge, color = BreakUTheme.colors.onPrimary, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.Schedule, null, tint = muted, modifier = Modifier.size(16.dp))
                    Text(detail, style = MaterialTheme.typography.bodySmall, color = muted)
                }
            }
            if (status is ScheduleStatus.Gap) {
                CircularPercent(progress = status.progress)
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onCalendarClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(BreakUTheme.radius.large),
            colors = ButtonDefaults.buttonColors(containerColor = BreakUTheme.colors.onPrimary, contentColor = BreakUTheme.colors.primary),
        ) {
            Text(
                if (status == ScheduleStatus.NoClasses) stringResource(Res.string.home_add_schedule) else stringResource(Res.string.home_view_schedule),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
