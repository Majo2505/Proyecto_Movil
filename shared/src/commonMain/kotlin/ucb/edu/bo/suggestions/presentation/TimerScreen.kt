package ucb.edu.bo.suggestions.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ucb.edu.bo.core.designsystem.BreakUTheme
import ucb.edu.bo.core.designsystem.accent
import ucb.edu.bo.core.designsystem.components.CategoryTag
import ucb.edu.bo.core.designsystem.components.ErrorView
import ucb.edu.bo.core.designsystem.components.LoadingView
import ucb.edu.bo.core.designsystem.components.PlaceLabel
import ucb.edu.bo.core.designsystem.components.PrimaryButton
import ucb.edu.bo.core.designsystem.container
import ucb.edu.bo.suggestions.domain.model.Suggestion

@Composable
fun TimerScreen(
    suggestionId: Int,
    onNavigateBack: () -> Unit,
    viewModel: TimerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(suggestionId) {
        viewModel.emitEvent(TimerEvent.OnLoad(suggestionId))
    }
    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                TimerEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    TimerContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun TimerContent(state: TimerState, onEvent: (TimerEvent) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            IconButton(onClick = { onEvent(TimerEvent.OnBackClick) }, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text("Tu descanso", style = MaterialTheme.typography.titleMedium, color = BreakUTheme.colors.primary)
        }

        val suggestion = state.suggestion
        when {
            state.isLoading -> LoadingView()
            state.error != null -> ErrorView(state.error, onRetry = { onEvent(TimerEvent.OnBackClick) })
            suggestion != null -> TimerBody(state, suggestion, onEvent)
        }
    }
}

@Composable
private fun TimerBody(state: TimerState, suggestion: Suggestion, onEvent: (TimerEvent) -> Unit) {
    val category = suggestion.category
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BreakUTheme.spacing.medium),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CategoryTag(category)
            PlaceLabel(suggestion.place)
        }
        Text(suggestion.title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text(
            suggestion.description,
            style = MaterialTheme.typography.bodyMedium,
            color = BreakUTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(BreakUTheme.spacing.large))
        Box(Modifier.size(220.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.size(220.dp),
                color = category.accent,
                trackColor = category.container,
                strokeWidth = 12.dp,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    state.remainingText,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = BreakUTheme.colors.onBackground,
                )
                Text(
                    when {
                        state.isFinished -> "Completado"
                        state.isRunning -> "En curso"
                        else -> "En pausa"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = BreakUTheme.colors.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(BreakUTheme.spacing.large))

        if (state.isFinished) {
            Text(
                "¡Bien hecho! Aprovechaste tu brecha.",
                style = MaterialTheme.typography.titleMedium,
                color = BreakUTheme.colors.primary,
                textAlign = TextAlign.Center,
            )
            PrimaryButton(text = "Volver a sugerencias", onClick = { onEvent(TimerEvent.OnBackClick) })
            TextButton(onClick = { onEvent(TimerEvent.OnRestartClick) }) { Text("Repetir") }
        } else {
            PrimaryButton(
                text = if (state.isRunning) "Pausar" else "Reanudar",
                onClick = { onEvent(TimerEvent.OnPauseResumeClick) },
            )
            TextButton(onClick = { onEvent(TimerEvent.OnFinishClick) }) { Text("Terminar ahora") }
        }
    }
}
