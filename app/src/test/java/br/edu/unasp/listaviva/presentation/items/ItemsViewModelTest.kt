package br.edu.unasp.listaviva.presentation.items

import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.domain.usecase.item.AddItemUseCase
import br.edu.unasp.listaviva.domain.usecase.item.ObserveGroupedItemsUseCase
import br.edu.unasp.listaviva.domain.usecase.item.SearchProductsUseCase
import br.edu.unasp.listaviva.fakes.FakeCategoryRepository
import br.edu.unasp.listaviva.fakes.FakeItemRepository
import br.edu.unasp.listaviva.fakes.FakeListRepository
import br.edu.unasp.listaviva.fakes.FakeNetworkMonitor
import br.edu.unasp.listaviva.fakes.FakeProductSearchRepository
import br.edu.unasp.listaviva.fakes.fakeItemList
import br.edu.unasp.listaviva.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ItemsViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private fun buildViewModel(
        typeId: String,
        fakeProductRepo: FakeProductSearchRepository = FakeProductSearchRepository(),
        fakeListRepo: FakeListRepository = FakeListRepository(initial = fakeItemList(id = 1))
    ): ItemsViewModel {
        val fakeItemRepo = FakeItemRepository()
        val fakeCategoryRepo = FakeCategoryRepository()
        return ItemsViewModel(
            listId = 1, listTypeId = typeId,
            itemRepository = fakeItemRepo, categoryRepository = fakeCategoryRepo,
            listRepository = fakeListRepo, networkMonitor = FakeNetworkMonitor(online = true),
            observeGroupedItems = ObserveGroupedItemsUseCase(fakeItemRepo, fakeCategoryRepo),
            addItem = AddItemUseCase(fakeItemRepo),
            searchProducts = SearchProductsUseCase(fakeProductRepo)
        )
    }

    @Test
    fun `farmacia nao dispara busca mesmo digitando no campo`() = runTest {
        val fakeProductRepo = FakeProductSearchRepository()
        val viewModel = buildViewModel(ListTypeRegistry.FARMACIA, fakeProductRepo)

        viewModel.onOpenSheetForCreate()
        viewModel.onSearchQueryChanged("dipirona")
        advanceTimeBy(500)
        advanceUntilIdle()

        assertEquals(0, fakeProductRepo.callCount)
        assertTrue(viewModel.sheetState.value.suggestions.isEmpty())
    }

    @Test
    fun `mercado dispara busca apos o debounce`() = runTest {
        val fakeProductRepo = FakeProductSearchRepository()
        val viewModel = buildViewModel(ListTypeRegistry.MERCADO, fakeProductRepo)

        viewModel.onOpenSheetForCreate()
        viewModel.onSearchQueryChanged("arroz")
        advanceTimeBy(500)
        advanceUntilIdle()

        assertEquals(1, fakeProductRepo.callCount)
    }

    @Test
    fun `lista removida emite evento ListNotFound (Fase 15)`() = runTest {
        val fakeListRepo = FakeListRepository(initial = fakeItemList(id = 1))
        val viewModel = buildViewModel(ListTypeRegistry.MERCADO, fakeListRepo = fakeListRepo)

        fakeListRepo.emitDeleted()
        advanceUntilIdle()

        val event = viewModel.events.first()
        assertTrue(event is ItemsEvent.ListNotFound)
    }
}
