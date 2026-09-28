package br.edu.unasp.listaviva.presentation.items

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.unasp.listaviva.domain.listtype.ListTypeConfig
import br.edu.unasp.listaviva.domain.model.Category
import br.edu.unasp.listaviva.presentation.error.toMessage

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ItemSheet(viewModel: ItemsViewModel, categories: List<Category>, typeConfig: ListTypeConfig) {
    val state by viewModel.sheetState.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    ModalBottomSheet(onDismissRequest = viewModel::onCloseSheet) {
        Column(Modifier.padding(24.dp)) {
            Text(if (state.editingItem == null) "Novo item" else "Editar item", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))

            if (typeConfig.hasProductSearch && !isOnline) {
                Text(
                    "Sem conexão. A busca de produtos está indisponível, mas você pode digitar o item manualmente.",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            OutlinedTextField(
                value = if (typeConfig.hasProductSearch && state.searchQuery.isNotBlank()) state.searchQuery else state.name,
                onValueChange = { text ->
                    if (typeConfig.hasProductSearch) viewModel.onSearchQueryChanged(text) else viewModel.onNameChanged(text)
                },
                label = { Text("Item") }, modifier = Modifier.fillMaxWidth()
            )

            if (typeConfig.hasProductSearch) {
                when {
                    state.isSearching -> Text("Buscando...", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                    state.searchError != null -> Text(
                        "${state.searchError!!.toMessage()} Você pode digitar o item manualmente.",
                        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    state.searchQuery.isNotBlank() && state.suggestions.isEmpty() -> Text(
                        "Nenhum produto encontrado. Digite o nome manualmente.",
                        style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp)
                    )
                    state.suggestions.isNotEmpty() -> Column(Modifier.padding(top = 8.dp)) {
                        state.suggestions.forEach { suggestion ->
                            Card(
                                onClick = { viewModel.onSuggestionChosen(suggestion) },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(suggestion.name, style = MaterialTheme.typography.bodyMedium)
                                    suggestion.brand?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                }
                            }
                        }
                    }
                }
            }

            if (typeConfig.usesQuantity) {
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = state.quantity.toString(),
                    onValueChange = { it.toIntOrNull()?.let(viewModel::onQuantityChanged) },
                    label = { Text("Quantidade") }, modifier = Modifier.fillMaxWidth()
                )
            }

            typeConfig.extraFieldLabel?.let { label ->
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = state.extraFieldValue, onValueChange = viewModel::onExtraFieldChanged,
                    label = { Text(label) }, modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(16.dp))
            Text("Categoria", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow {
                categories.forEach { category ->
                    FilterChip(
                        selected = state.categoryId == category.id,
                        onClick = { viewModel.onCategorySelected(category.id) },
                        label = { Text(category.name) },
                        modifier = Modifier.padding(end = 8.dp, bottom = 8.dp)
                    )
                }
                AssistChip(onClick = { /* mini-campo de nova categoria: refinamento de UI, Fase 3 §6 */ }, label = { Text("+ Nova categoria") })
            }

            state.formError?.let {
                Spacer(Modifier.height(8.dp))
                Text(it.toMessage(), color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = viewModel::onCloseSheet) { Text("Cancelar") }
                Spacer(Modifier.width(12.dp))
                Button(onClick = viewModel::onSaveItem) { Text(if (state.editingItem == null) "Adicionar" else "Salvar") }
            }
        }
    }
}
