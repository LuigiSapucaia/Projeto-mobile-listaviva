package br.edu.unasp.listaviva.presentation.lists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.presentation.error.toMessage

@Composable
fun ListFormScreen(viewModel: ListFormViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(if (uiState.isEditing) "Editar lista" else "Nova lista", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = uiState.name, onValueChange = viewModel::onNameChanged,
            label = { Text("Nome da lista") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Text("Tipo", style = MaterialTheme.typography.labelLarge)
        if (uiState.isEditing) {
            Text("O tipo não pode ser alterado", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        LazyRow {
            items(ListTypeRegistry.all()) { type ->
                FilterChip(
                    selected = uiState.selectedTypeId == type.id,
                    onClick = { viewModel.onTypeSelected(type.id) },
                    label = { Text(type.displayName) },
                    enabled = !uiState.isEditing,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }

        uiState.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it.toMessage(), color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(32.dp))
        Button(onClick = viewModel::onSave, enabled = !uiState.isSaving, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Salvar")
        }
    }
}
