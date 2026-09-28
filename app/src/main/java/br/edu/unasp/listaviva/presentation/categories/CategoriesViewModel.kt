package br.edu.unasp.listaviva.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.Category
import br.edu.unasp.listaviva.domain.repository.CategoryRepository
import br.edu.unasp.listaviva.domain.repository.ListRepository
import br.edu.unasp.listaviva.domain.usecase.category.CountItemsInCategoryUseCase
import br.edu.unasp.listaviva.domain.usecase.category.CreateCategoryUseCase
import br.edu.unasp.listaviva.domain.usecase.category.DeleteCategoryUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface CategoriesUiState {
    data object Loading : CategoriesUiState
    data object Empty : CategoriesUiState
    data class Content(val categories: List<Category>) : CategoriesUiState
    data class Error(val error: AppError) : CategoriesUiState
}

sealed interface CategoriesEvent {
    data class ShowError(val error: AppError) : CategoriesEvent
    /** RN08: a UI usa esse número para montar "N itens ficarão sem categoria" antes de confirmar. */
    data class ConfirmDeletion(val category: Category, val affectedItemCount: Int) : CategoriesEvent
    /** Fase 15: a lista-mãe foi excluída em outra tela enquanto esta estava aberta. */
    data object ListNotFound : CategoriesEvent
}

class CategoriesViewModel(
    private val listId: Long,
    private val listRepository: ListRepository,
    private val categoryRepository: CategoryRepository,
    private val createCategory: CreateCategoryUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
    private val countItemsInCategory: CountItemsInCategoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CategoriesUiState>(CategoriesUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<CategoriesEvent>()
    val events = _events.receiveAsFlow()

    init {
        categoryRepository.observeForList(listId)
            .onEach { categories ->
                _uiState.value = if (categories.isEmpty()) CategoriesUiState.Empty else CategoriesUiState.Content(categories)
            }
            .launchIn(viewModelScope)

        // Fase 15: detecta a lista sendo excluída enquanto esta tela está aberta.
        listRepository.observeById(listId)
            .onEach { list -> if (list == null) _events.send(CategoriesEvent.ListNotFound) }
            .launchIn(viewModelScope)
    }

    fun onCreate(name: String, colorIndex: Int) {
        viewModelScope.launch {
            val sortOrder = (_uiState.value as? CategoriesUiState.Content)?.categories?.size ?: 0
            val result = createCategory(listId, name, colorIndex, sortOrder)
            if (result is AppResult.Failure) _events.send(CategoriesEvent.ShowError(result.error))
        }
    }

    fun onRequestDelete(category: Category) {
        viewModelScope.launch {
            val count = countItemsInCategory(category.id)
            _events.send(CategoriesEvent.ConfirmDeletion(category, count))
        }
    }

    fun onConfirmDelete(category: Category) {
        viewModelScope.launch {
            val result = deleteCategory(category)
            if (result is AppResult.Failure) _events.send(CategoriesEvent.ShowError(result.error))
        }
    }
}
