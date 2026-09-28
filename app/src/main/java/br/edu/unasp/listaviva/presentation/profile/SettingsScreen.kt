package br.edu.unasp.listaviva.presentation.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(viewModel: ProfileViewModel, onSignedOut: () -> Unit) {
    var confirmOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is ProfileEvent.SignedOut) onSignedOut()
        }
    }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Configurações", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        ListItem(headlineContent = { Text("Tipos de interesse") })
        ListItem(headlineContent = { Text("Sobre o app") }, supportingContent = { Text("Dados de mercado via Open Food Facts") })
        ListItem(
            headlineContent = { Text("Sair", color = MaterialTheme.colorScheme.error) },
            modifier = Modifier.clickable { confirmOpen = true }
        )
    }

    if (confirmOpen) {
        AlertDialog(
            onDismissRequest = { confirmOpen = false },
            title = { Text("Sair da conta?") },
            confirmButton = {
                TextButton(onClick = { confirmOpen = false; viewModel.onSignOut() }) {
                    Text("Sair", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmOpen = false }) { Text("Cancelar") } }
        )
    }
}
