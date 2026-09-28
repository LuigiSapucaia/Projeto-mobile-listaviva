package br.edu.unasp.listaviva.presentation.categories

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unasp.listaviva.presentation.components.CategoryCard
import br.edu.unasp.listaviva.presentation.components.EmptyStateView
import br.edu.unasp.listaviva.presentation.components.ErrorStateView
import br.edu.unasp.listaviva.presentation.components.LoadingView
import br.edu.unasp.listaviva.presentation.error.toMessage

@Composable
fun CategoriesScreen(viewModel: CategoriesViewModel, padding: PaddingValues, onListNotFound: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    var sheetOpen by remember { mutableStateOf(false) }
    var confirmDeleteInfo by remember { mutableStateOf<CategoriesEvent.ConfirmDeletion?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CategoriesEvent.ConfirmDeletion -> confirmDeleteInfo = event
                is CategoriesEvent.ShowError -> snackbarHostState.showSnackbar(event.error.toString())
                CategoriesEvent.ListNotFound -> onListNotFound()
            }
        }
    }

    Scaffold(
        modifier = Modifier.padding(padding),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = { FloatingActionButton(onClick = { sheetOpen = true }) { Icon(Icons.Filled.Add, contentDescription = "Nova categoria") } }
    ) { inner ->
        Column(Modifier.padding(inner).padding(horizontal = 20.dp)) {
            Text("Organização", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Categorias", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 16.dp))

            when (val state = uiState) {
                CategoriesUiState.Loading -> LoadingView()
                CategoriesUiState.Empty -> EmptyStateView("Nenhuma categoria. Crie uma para organizar seus itens.")
                is CategoriesUiState.Error -> ErrorStateView(state.error.toMessage())
                is CategoriesUiState.Content -> LazyColumn {
                    items(state.categories, key = { it.id }) { category ->
                        CategoryCard(
                            name = category.name, colorIndex = category.colorIndex,
                            itemCount = 0, // refinamento pendente: expor a contagem por categoria no UiState
                            onClick = { viewModel.onRequestDelete(category) },
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }

    if (sheetOpen) {
        CategorySheet(onDismiss = { sheetOpen = false }, onSave = { name, color -> viewModel.onCreate(name, color); sheetOpen = false })
    }

    confirmDeleteInfo?.let { info ->
        AlertDialog(
            onDismissRequest = { confirmDeleteInfo = null },
            title = { Text("Excluir categoria?") },
            text = { Text("${info.affectedItemCount} itens ficarão sem categoria.") },
            confirmButton = {
                TextButton(onClick = { viewModel.onConfirmDelete(info.category); confirmDeleteInfo = null }) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmDeleteInfo = null }) { Text("Cancelar") } }
        )
    }
}
