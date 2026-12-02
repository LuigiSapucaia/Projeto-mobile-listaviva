package br.edu.unasp.listaviva.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unasp.listaviva.presentation.components.AvatarImage
import br.edu.unasp.listaviva.presentation.components.LoadingView

@Composable
fun ProfileScreen(viewModel: ProfileViewModel, padding: PaddingValues, onEditProfile: () -> Unit, onOpenSettings: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()

    Column(Modifier.padding(padding).padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Perfil", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        when (val state = uiState) {
            ProfileUiState.Loading -> LoadingView()
            is ProfileUiState.Content -> {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    AvatarImage(photoPath = state.user.photoUrl, size = 64.dp)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(state.user.displayName, style = MaterialTheme.typography.titleLarge)
                        Text(state.user.email, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            is ProfileUiState.Error -> Text("Não foi possível carregar o perfil.")
        }

        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onEditProfile, modifier = Modifier.fillMaxWidth()) { Text("Editar perfil") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) { Text("Configurações") }
    }
}
