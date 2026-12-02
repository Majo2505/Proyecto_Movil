package ucb.edu.bo.home.presentation

import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.components.ActivityRow
import ucb.edu.bo.core.designsystem.components.BrandCard
import ucb.edu.bo.core.designsystem.components.CategoryChip
import ucb.edu.bo.core.designsystem.components.CircularPercent
import ucb.edu.bo.core.designsystem.components.EmptyView
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.OfflineBanner
import ucb.edu.bo.core.designsystem.components.ScreenTitle
import ucb.edu.bo.core.designsystem.components.SectionHeader
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.schedule.domain.model.ScheduleStatus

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
        Text(
            text = state.appConfig.mensajeBienvenida,
            style = MaterialTheme.typography.bodyMedium,
            color = BreakUTheme.colors.onSurfaceVariant,
        )
        if (state.isOffline) OfflineBanner()

        when {
            state.isLoading -> LoadingView()
            state.error != null -> ErrorView(state.error, onRetry = { onEvent(HomeEvent.OnRetry) })
            else -> {
                state.status?.let { StatusCard(it, onCalendarClick = { onEvent(HomeEvent.OnCalendarClick) }) }

                if (state.appConfig.mostrarPromo) {
                    PromoCard()
                }

                Spacer(Modifier.height(4.dp))
                Text("¿Cómo te sientes?", style = MaterialTheme.typography.titleMedium)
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

                OutlinedButton(
                    onClick = { onEvent(HomeEvent.OnMoodClick) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(
                        "Elige tu mood",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                SectionHeader("Sugerencias para ti", actionText = "Ver todo", onAction = { onEvent(HomeEvent.OnSeeAllClick) })
                val visibleSuggestions = state.suggestions.take(state.appConfig.maxSugerenciasHome)
                if (visibleSuggestions.isEmpty()) {
                    EmptyView("No hay sugerencias que entren en tu tiempo libre")
                } else {
                    visibleSuggestions.forEach { s ->
                        ActivityRow(title = s.title, place = s.place, minutes = s.minutes, category = s.category)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PromoCard() {
    BrandCard {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "¡Promoción Especial!",
                style = MaterialTheme.typography.titleMedium,
                color = BreakUTheme.colors.onPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Aprovecha tus brechas de hoy y participa en actividades con tus compañeros.",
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
            "Brecha actual",
            "${status.freeMinutes} minutos libres",
            "Próximo: ${status.nextClass} (${status.nextClassTime})",
        )
        is ScheduleStatus.InClass -> Triple(
            "En clase",
            status.className,
            "Termina a las ${status.endsAt} · faltan ${status.minutesLeft} min",
        )
        ScheduleStatus.DayFinished -> Triple(
            "Hoy",
            "Terminaste tus clases",
            "Disfruta tu tiempo libre",
        )
        ScheduleStatus.NoClasses -> Triple(
            "Tu horario",
            "Aún no registraste tus clases",
            "Agrégalas para calcular tus brechas",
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
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BreakUTheme.colors.onPrimary, contentColor = BreakUTheme.colors.primary),
        ) {
            Text(
                if (status == ScheduleStatus.NoClasses) "Agregar mi horario" else "Ver calendario completo",
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
