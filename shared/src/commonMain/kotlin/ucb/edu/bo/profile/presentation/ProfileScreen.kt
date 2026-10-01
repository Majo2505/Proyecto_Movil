package ucb.edu.bo.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ucb.edu.bo.core.designsystem.ColorMarca
import ucb.edu.bo.core.designsystem.EstudioTinte
import ucb.edu.bo.core.designsystem.NeutroMedio

/** Placeholder: el perfil aún no está en el Figma. */
@Composable
fun ProfileScreen() {
    Column(
        Modifier.fillMaxSize(),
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
        Text("Próximamente", style = MaterialTheme.typography.bodyMedium, color = NeutroMedio)
    }
}
