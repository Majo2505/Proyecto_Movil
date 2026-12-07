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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Groups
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
import proyecto.shared.generated.resources.home_choose_mood
import proyecto.shared.generated.resources.home_empty_suggestions
import proyecto.shared.generated.resources.home_error_load_info
import proyecto.shared.generated.resources.home_error_load_schedule
import proyecto.shared.generated.resources.home_mood_change
import proyecto.shared.generated.resources.home_mood_msg_energetic
import proyecto.shared.generated.resources.home_mood_msg_focused
import proyecto.shared.generated.resources.home_mood_msg_social
import proyecto.shared.generated.resources.home_mood_msg_tired
import proyecto.shared.generated.resources.home_mood_recommended_title
import proyecto.shared.generated.resources.home_mood_title
import proyecto.shared.generated.resources.home_promo_description
import proyecto.shared.generated.resources.home_promo_title
import proyecto.shared.generated.resources.home_see_all
import proyecto.shared.generated.resources.home_suggestions_title
import proyecto.shared.generated.resources.home_welcome_message
import proyecto.shared.generated.resources.mood_energetic
import proyecto.shared.generated.resources.mood_focused
import proyecto.shared.generated.resources.mood_social
import proyecto.shared.generated.resources.mood_tired
import ucb.edu.bo.core.config.domain.model.AppConfig
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.components.BrandCard
import ucb.edu.bo.core.designsystem.components.BreakUCard
import ucb.edu.bo.core.designsystem.components.BreakUFilterChip
import ucb.edu.bo.core.designsystem.components.icon
import ucb.edu.bo.core.designsystem.components.label
import ucb.edu.bo.core.designsystem.components.EmptyView
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.OfflineBanner
import ucb.edu.bo.core.designsystem.components.BrandHeader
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
        BrandHeader()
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
                    horizontalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.small),
                    verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.extraSmall),
                ) {
                    Category.entries.forEach { category ->
                        BreakUFilterChip(
                            label = category.label,
                            selected = destacada == category,
                            onClick = { onEvent(HomeEvent.OnCategoryClick(category)) },
                            icon = category.icon,
                            category = category,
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
                            HomeSuggestionRow(title = s.title, place = s.place, minutes = s.minutes, category = s.category)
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
                            HomeSuggestionRow(title = s.title, place = s.place, minutes = s.minutes, category = s.category)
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

