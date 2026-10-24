package ucb.edu.bo.home.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.components.ActivityRow
import ucb.edu.bo.core.designsystem.components.BrandCard
import ucb.edu.bo.core.designsystem.components.CategoryChip
import ucb.edu.bo.core.designsystem.components.CircularPercent
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.ScreenTitle
import ucb.edu.bo.core.designsystem.components.SectionHeader
import ucb.edu.bo.core.domain.Category
import ucb.edu.bo.home.domain.model.Gap

@Composable
fun HomeScreen(
    onNavigateToMood: () -> Unit,
    onNavigateToSuggestions: (Category?) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToMood -> onNavigateToMood()
                is HomeEffect.NavigateToSuggestions -> onNavigateToSuggestions(effect.category)
            }
        }
    }

    HomeContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun HomeContent(state: HomeState, onEvent: (HomeEvent) -> Unit) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenTitle("BreakU")
        Text(
            text = state.appConfig.mensajeBienvenida,
            style = MaterialTheme.typography.bodyMedium,
            color = BreakUTheme.colors.onSurfaceVariant,
        )

        when {
            state.isLoading -> LoadingView()
            state.error != null -> ErrorView(state.error, onRetry = { onEvent(HomeEvent.OnRetry) })
            else -> {
                state.gap?.let { GapCard(it, onCalendarClick = { onEvent(HomeEvent.OnCalendarClick) }) }

                if (state.appConfig.mostrarPromo) {
                    PromoCard()
                }

                Spacer(Modifier.height(4.dp))
                Text("¿Cómo te sientes?", style = MaterialTheme.typography.titleMedium)
                val destacada = state.appConfig.categoryDestacadaEnum
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Category.entries.forEach { category ->
                        CategoryChip(
                            category = category,
                            selected = destacada == category,
                            onClick = { onEvent(HomeEvent.OnCategoryClick(category)) },
                        )
                    }
                    Text(
                        "Elige tu mood",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BreakUTheme.colors.primary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable { onEvent(HomeEvent.OnMoodClick) },
                    )
                }

                SectionHeader("Sugerencias para ti", actionText = "See All", onAction = { onEvent(HomeEvent.OnSeeAllClick) })
                val visibleSuggestions = state.suggestions.take(state.appConfig.maxSugerenciasHome)
                visibleSuggestions.forEach { s ->
                    ActivityRow(title = s.title, place = s.place, minutes = s.minutes, category = s.category)
                }
                Spacer(Modifier.height(8.dp))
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
private fun GapCard(gap: Gap, onCalendarClick: () -> Unit) {
    BrandCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Brecha actual", style = MaterialTheme.typography.bodySmall, color = BreakUTheme.colors.onPrimary.copy(alpha = 0.8f))
                Text(
                    "${gap.freeMinutes} minutos libres",
                    style = MaterialTheme.typography.titleLarge,
                    color = BreakUTheme.colors.onPrimary,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.Schedule, null, tint = BreakUTheme.colors.onPrimary.copy(alpha = 0.8f), modifier = Modifier.size(12.dp))
                    Text(
                        "Próximo: ${gap.nextClass} (${gap.nextClassTime})",
                        style = MaterialTheme.typography.bodySmall,
                        color = BreakUTheme.colors.onPrimary.copy(alpha = 0.8f),
                    )
                }
            }
            CircularPercent(progress = gap.progress)
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onCalendarClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BreakUTheme.colors.onPrimary, contentColor = BreakUTheme.colors.primary),
        ) {
            Text("Ver calendario completo", fontWeight = FontWeight.SemiBold)
        }
    }
}