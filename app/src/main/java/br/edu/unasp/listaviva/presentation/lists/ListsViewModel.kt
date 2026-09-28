package br.edu.unasp.listaviva.presentation.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.ItemList
import br.edu.unasp.listaviva.domain.repository.ListRepository
import br.edu.unasp.listaviva.domain.usecase.auth.ObserveCurrentUidUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface ListsUiState {
    data object Loading : ListsUiState
    data object Empty : ListsUiState
    data class Content(val lists: List<ItemList>) : ListsUiState
    data class Error(val error: AppError) : ListsUiState
}

sealed interface ListsEvent {
    data class ShowError(val error: AppError) : ListsEvent
}

/** RF08–RF11. Não valida nada (RN02 já mora no CreateListUseCase/ListFormViewModel). */
class ListsViewModel(
    private val observeCurrentUid: ObserveCurrentUidUseCase,
    private val listRepository: ListRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ListsUiState>(ListsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<ListsEvent>()
    val events = _events.receiveAsFlow()

    init {
        observeCurrentUid.uid
            .filterNotNull()
            .flatMapLatest { uid -> listRepository.observeAllForUser(uid) }
            .onEach { lists ->
                _uiState.value = if (lists.isEmpty()) ListsUiState.Empty else ListsUiState.Content(lists)
            }
            .launchIn(viewModelScope)
    }

    fun onRename(list: ItemList, newName: String) {
        viewModelScope.launch {
            val result = listRepository.rename(list, newName)
            if (result is AppResult.Failure) _events.send(ListsEvent.ShowError(result.error))
        }
    }

    fun onDelete(list: ItemList) {
        viewModelScope.launch {
            val result = listRepository.delete(list)
            if (result is AppResult.Failure) _events.send(ListsEvent.ShowError(result.error))
        }
    }
}
