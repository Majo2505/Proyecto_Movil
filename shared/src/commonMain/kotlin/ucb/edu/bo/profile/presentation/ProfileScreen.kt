package ucb.edu.bo.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ucb.edu.bo.core.designsystem.ColorMarca
import ucb.edu.bo.core.designsystem.EstudioTinte
import ucb.edu.bo.core.designsystem.NeutroMedio
import ucb.edu.bo.core.designsystem.components.PrimaryButton

@Composable
fun ProfileScreen(
    onNavigateToLogin: () -> Unit,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ProfileEffect.NavigateToLogin -> onNavigateToLogin()
            }
        }
    }

    ProfileContent(state = state, onEvent = viewModel::emitEvent)
}

@Composable
fun ProfileContent(state: ProfileState, onEvent: (ProfileEvent) -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Icon(
            Icons.Filled.Person,
            contentDescription = null,
            tint = ColorMarca,
            modifier = Modifier.size(96.dp).clip(CircleShape).background(EstudioTinte),
        )
        Text("Perfil", style = MaterialTheme.typography.titleLarge)
        if (state.email != null) {
            Text(state.email, style = MaterialTheme.typography.bodyLarge)
        }
        Text("Sesión iniciada", style = MaterialTheme.typography.bodySmall, color = NeutroMedio)
        PrimaryButton(
            text = if (state.isLoading) "Cerrando sesión..." else "Cerrar sesión",
            onClick = { onEvent(ProfileEvent.OnLogoutClick) },
            enabled = !state.isLoading,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}