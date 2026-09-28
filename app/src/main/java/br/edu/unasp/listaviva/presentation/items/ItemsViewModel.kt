package br.edu.unasp.listaviva.presentation.items

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.core.NetworkMonitorContract
import br.edu.unasp.listaviva.domain.listtype.ListTypeConfig
import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.domain.model.Category
import br.edu.unasp.listaviva.domain.model.Item
import br.edu.unasp.listaviva.domain.model.ProductSuggestion
import br.edu.unasp.listaviva.domain.repository.CategoryRepository
import br.edu.unasp.listaviva.domain.repository.ItemRepository
import br.edu.unasp.listaviva.domain.repository.ListRepository
import br.edu.unasp.listaviva.domain.usecase.item.AddItemUseCase
import br.edu.unasp.listaviva.domain.usecase.item.ItemsOverview
import br.edu.unasp.listaviva.domain.usecase.item.ObserveGroupedItemsUseCase
import br.edu.unasp.listaviva.domain.usecase.item.SearchProductsUseCase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ItemsUiState {
    data object Loading : ItemsUiState
    data object Empty : ItemsUiState
    data class Content(val overview: ItemsOverview) : ItemsUiState
    data class Error(val error: AppError) : ItemsUiState
}

data class ItemSheetState(
    val isOpen: Boolean = false,
    val editingItem: Item? = null,
    val name: String = "",
    val quantity: Int = 1,
    val categoryId: Long? = null,
    val extraFieldValue: String = "",
    val searchQuery: String = "",
    val suggestions: List<ProductSuggestion> = emptyList(),
    val isSearching: Boolean = false,
    val searchError: AppError? = null,
    val chosenSuggestion: ProductSuggestion? = null,
    val formError: AppError? = null
)

sealed interface ItemsEvent {
    data class ShowError(val error: AppError) : ItemsEvent
    data class ItemDeleted(val item: Item) : ItemsEvent
    /** Fase 15: a lista foi excluída em outra tela enquanto esta estava aberta. */
    data object ListNotFound : ItemsEvent
}

/** RF12–RF16 e RF20. Também controla o estado do bottom sheet (S08). */
@OptIn(FlowPreview::class)
class ItemsViewModel(
    private val listId: Long,
    private val listTypeId: String,
    private val itemRepository: ItemRepository,
    private val categoryRepository: CategoryRepository,
    private val listRepository: ListRepository,
    private val networkMonitor: NetworkMonitorContract,
    private val observeGroupedItems: ObserveGroupedItemsUseCase,
    private val addItem: AddItemUseCase,
    private val searchProducts: SearchProductsUseCase
) : ViewModel() {

    val listTypeConfig: ListTypeConfig = ListTypeRegistry.resolve(listTypeId)

    private val _uiState = MutableStateFlow<ItemsUiState>(ItemsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories = _categories.asStateFlow()

    private val _sheetState = MutableStateFlow(ItemSheetState())
    val sheetState = _sheetState.asStateFlow()

    private val _events = Channel<ItemsEvent>()
    val events = _events.receiveAsFlow()

    val isOnline = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    private val searchQueryFlow = MutableSharedFlow<String>(replay = 1)

    init {
        observeGroupedItems(listId)
            .onEach { overview ->
                _uiState.value = if (overview.totalCount == 0) ItemsUiState.Empty else ItemsUiState.Content(overview)
            }
            .launchIn(viewModelScope)

        categoryRepository.observeForList(listId)
            .onEach { _categories.value = it }
            .launchIn(viewModelScope)

        // RF20: debounce evita uma requisição por tecla digitada.
        searchQueryFlow
            .debounce(400)
            .distinctUntilChanged()
            .onEach { query -> runSearch(query) }
            .launchIn(viewModelScope)

        // Fase 15: detecta a lista sendo excluída enquanto esta tela está aberta.
        listRepository.observeById(listId)
            .onEach { list -> if (list == null) _events.send(ItemsEvent.ListNotFound) }
            .launchIn(viewModelScope)
    }

    fun onToggleDone(item: Item) {
        viewModelScope.launch {
            val result = itemRepository.setDone(item.id, !item.isDone)
            if (result is AppResult.Failure) _events.send(ItemsEvent.ShowError(result.error))
        }
    }

    fun onDeleteItem(item: Item) {
        viewModelScope.launch {
            val result = itemRepository.delete(item)
            when (result) {
                is AppResult.Success -> _events.send(ItemsEvent.ItemDeleted(item))
                is AppResult.Failure -> _events.send(ItemsEvent.ShowError(result.error))
            }
        }
    }

    fun onUndoDelete(item: Item) {
        viewModelScope.launch { itemRepository.add(item.copy(id = 0)) }
    }

    // ---------------- Sheet (S08) ----------------

    fun onOpenSheetForCreate() { _sheetState.value = ItemSheetState(isOpen = true) }

    fun onOpenSheetForEdit(item: Item) {
        _sheetState.value = ItemSheetState(
            isOpen = true, editingItem = item, name = item.name, quantity = item.quantity,
            categoryId = item.categoryId, extraFieldValue = item.extras["note"].orEmpty()
        )
    }

    fun onCloseSheet() { _sheetState.value = ItemSheetState() }

    fun onNameChanged(name: String) { _sheetState.value = _sheetState.value.copy(name = name, formError = null) }
    fun onQuantityChanged(quantity: Int) { _sheetState.value = _sheetState.value.copy(quantity = quantity) }
    fun onCategorySelected(categoryId: Long?) { _sheetState.value = _sheetState.value.copy(categoryId = categoryId) }
    fun onExtraFieldChanged(value: String) { _sheetState.value = _sheetState.value.copy(extraFieldValue = value) }

    fun onSearchQueryChanged(query: String) {
        _sheetState.value = _sheetState.value.copy(searchQuery = query, chosenSuggestion = null)
        searchQueryFlow.tryEmit(query)
    }

    fun onSuggestionChosen(suggestion: ProductSuggestion) {
        _sheetState.value = _sheetState.value.copy(
            name = suggestion.name, chosenSuggestion = suggestion, suggestions = emptyList()
        )
    }

    fun onSaveItem() {
        val state = _sheetState.value
        viewModelScope.launch {
            val result = state.editingItem?.let { editing ->
                itemRepository.update(
                    editing.copy(
                        name = state.name.trim(), quantity = state.quantity, categoryId = state.categoryId,
                        extras = if (state.extraFieldValue.isNotBlank()) mapOf("note" to state.extraFieldValue) else editing.extras
                    )
                )
            } ?: addItem(
                listId = listId, categoryId = state.categoryId, name = state.name, quantity = state.quantity,
                extraFieldValue = state.extraFieldValue, chosenSuggestion = state.chosenSuggestion
            )

            when (result) {
                is AppResult.Success -> onCloseSheet()
                is AppResult.Failure -> _sheetState.value = state.copy(formError = result.error)
            }
        }
    }

    private suspend fun runSearch(query: String) {
        if (query.isBlank()) {
            _sheetState.value = _sheetState.value.copy(suggestions = emptyList(), isSearching = false, searchError = null)
            return
        }
        _sheetState.value = _sheetState.value.copy(isSearching = true, searchError = null)
        when (val result = searchProducts(listTypeId, query)) {
            is AppResult.Success -> _sheetState.value = _sheetState.value.copy(isSearching = false, suggestions = result.data)
            is AppResult.Failure -> _sheetState.value = _sheetState.value.copy(isSearching = false, searchError = result.error)
        }
    }
}
