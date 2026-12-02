package br.edu.unasp.listaviva.presentation.lists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.domain.model.ItemList
import br.edu.unasp.listaviva.presentation.components.EmptyStateView
import br.edu.unasp.listaviva.presentation.components.ErrorStateView
import br.edu.unasp.listaviva.presentation.components.LoadingView
import br.edu.unasp.listaviva.presentation.error.toMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListsScreen(
    viewModel: ListsViewModel,
    padding: PaddingValues,
    onCreateList: () -> Unit,
    onOpenList: (ItemList) -> Unit,
    onEditList: (ItemList) -> Unit,
    onOpenSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier.padding(padding),
        topBar = {
            TopAppBar(
                title = { Text("Minhas listas") },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Person, contentDescription = "Ir para configurações")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateList) { Icon(Icons.Filled.Add, contentDescription = "Nova lista") }
        }
    ) { inner ->
        Box(Modifier.padding(inner).fillMaxSize()) {
            when (val state = uiState) {
                ListsUiState.Loading -> LoadingView()
                ListsUiState.Empty -> EmptyStateView("Nenhuma lista ainda.", actionLabel = "Criar primeira lista", onAction = onCreateList)
                is ListsUiState.Error -> ErrorStateView(state.error.toMessage())
                is ListsUiState.Content -> LazyColumn(
                    modifier = Modifier.padding(horizontal = 20.dp).fillMaxSize(),
                    // Conteúdo centralizado verticalmente: com poucas listas, os cards
                    // ficam no meio da tela em vez de empurrados lá no topo — menos
                    // esticada de dedo pra alcançar o que acabou de ser criado.
                    verticalArrangement = Arrangement.Center
                ) {
                    items(state.lists, key = { it.id }) { list ->
                        ListCard(list = list, onClick = { onOpenList(list) }, onEdit = { onEditList(list) })
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ListCard(list: ItemList, onClick: () -> Unit, onEdit: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(list.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    ListTypeRegistry.resolve(list.typeId).displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar lista")
            }
        }
    }
}
