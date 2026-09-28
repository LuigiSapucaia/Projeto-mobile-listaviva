package br.edu.unasp.listaviva.presentation.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.domain.model.ItemList
import br.edu.unasp.listaviva.domain.repository.ListRepository
import br.edu.unasp.listaviva.domain.usecase.auth.ObserveCurrentUidUseCase
import br.edu.unasp.listaviva.domain.usecase.list.CreateListUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ListFormUiState(
    val name: String = "",
    val selectedTypeId: String? = null,
    val isEditing: Boolean = false, // RN03: tipo travado quando true
    val isSaving: Boolean = false,
    val error: AppError? = null
)

sealed interface ListFormEvent {
    data object Saved : ListFormEvent
}

class ListFormViewModel(
    private val observeCurrentUid: ObserveCurrentUidUseCase,
    private val createList: CreateListUseCase,
    private val listRepository: ListRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListFormUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<ListFormEvent>()
    val events = _events.receiveAsFlow()

    private var editingList: ItemList? = null

    fun loadForEdit(list: ItemList) {
        editingList = list
        _uiState.value = ListFormUiState(name = list.name, selectedTypeId = list.typeId, isEditing = true)
    }

    fun onNameChanged(name: String) = _uiState.update { it.copy(name = name, error = null) }

    fun onTypeSelected(typeId: String) {
        if (_uiState.value.isEditing) return // RN03
        _uiState.update { it.copy(selectedTypeId = typeId) }
    }

    fun onSave() {
        val state = _uiState.value
        val typeId = state.selectedTypeId ?: ListTypeRegistry.MERCADO

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            val result = editingList?.let { current ->
                listRepository.rename(current, state.name)
            } ?: run {
                val uid = observeCurrentUid.uid.filterNotNull().first()
                createList(uid, state.name, typeId)
            }

            when (result) {
                is AppResult.Success -> _events.send(ListFormEvent.Saved)
                is AppResult.Failure -> _uiState.update { it.copy(isSaving = false, error = result.error) }
            }
        }
    }
}
