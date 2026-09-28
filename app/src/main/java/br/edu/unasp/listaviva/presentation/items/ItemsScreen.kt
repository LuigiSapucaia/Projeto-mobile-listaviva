package br.edu.unasp.listaviva.presentation.items

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unasp.listaviva.presentation.components.CategoryHeaderRow
import br.edu.unasp.listaviva.presentation.components.EmptyStateView
import br.edu.unasp.listaviva.presentation.components.ErrorStateView
import br.edu.unasp.listaviva.presentation.components.ItemRow
import br.edu.unasp.listaviva.presentation.components.LoadingView
import br.edu.unasp.listaviva.presentation.components.ProgressBar
import br.edu.unasp.listaviva.presentation.error.toMessage

@Composable
fun ItemsScreen(viewModel: ItemsViewModel, padding: PaddingValues, onListNotFound: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState by viewModel.sheetState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ItemsEvent.ShowError -> snackbarHostState.showSnackbar(event.error.toString())
                is ItemsEvent.ItemDeleted -> {
                    val result = snackbarHostState.showSnackbar("Item excluído", actionLabel = "Desfazer")
                    if (result == SnackbarResult.ActionPerformed) viewModel.onUndoDelete(event.item)
                }
                ItemsEvent.ListNotFound -> onListNotFound()
            }
        }
    }

    Scaffold(
        modifier = Modifier.padding(padding),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::onOpenSheetForCreate) { Icon(Icons.Filled.Add, contentDescription = "Novo item") }
        }
    ) { inner ->
        Box(Modifier.padding(inner).padding(horizontal = 20.dp)) {
            when (val state = uiState) {
                ItemsUiState.Loading -> LoadingView()
                ItemsUiState.Empty -> EmptyStateView("Esta lista está vazia. Toque em + para adicionar o primeiro item.")
                is ItemsUiState.Error -> ErrorStateView(state.error.toMessage())
                is ItemsUiState.Content -> Column {
                    ProgressBar(done = state.overview.doneCount, total = state.overview.totalCount, modifier = Modifier.padding(vertical = 12.dp))
                    LazyColumn {
                        state.overview.groups.forEach { group ->
                            item {
                                CategoryHeaderRow(
                                    name = group.category?.name ?: "Sem categoria",
                                    colorIndex = group.category?.colorIndex ?: 7,
                                    itemCount = group.items.size
                                )
                            }
                            items(group.items, key = { it.id }) { itemModel ->
                                ItemRow(
                                    item = itemModel,
                                    onToggleDone = { viewModel.onToggleDone(itemModel) },
                                    onClick = { viewModel.onOpenSheetForEdit(itemModel) },
                                    onDelete = { viewModel.onDeleteItem(itemModel) },
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (sheetState.isOpen) {
        val categories by viewModel.categories.collectAsState()
        ItemSheet(viewModel = viewModel, categories = categories, typeConfig = viewModel.listTypeConfig)
    }
}
