package br.edu.unasp.listaviva.presentation.categories

import br.edu.unasp.listaviva.domain.usecase.category.CountItemsInCategoryUseCase
import br.edu.unasp.listaviva.domain.usecase.category.CreateCategoryUseCase
import br.edu.unasp.listaviva.domain.usecase.category.DeleteCategoryUseCase
import br.edu.unasp.listaviva.fakes.FakeCategoryRepository
import br.edu.unasp.listaviva.fakes.FakeListRepository
import br.edu.unasp.listaviva.fakes.fakeItemList
import br.edu.unasp.listaviva.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CategoriesViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private fun buildViewModel(
        fakeCategoryRepo: FakeCategoryRepository,
        fakeListRepo: FakeListRepository = FakeListRepository(initial = fakeItemList(id = 1))
    ) = CategoriesViewModel(
        listId = 1, listRepository = fakeListRepo, categoryRepository = fakeCategoryRepo,
        createCategory = CreateCategoryUseCase(fakeCategoryRepo),
        deleteCategory = DeleteCategoryUseCase(fakeCategoryRepo),
        countItemsInCategory = CountItemsInCategoryUseCase(fakeCategoryRepo)
    )

    @Test
    fun `sem categorias o estado inicial e Empty`() = runTest {
        val viewModel = buildViewModel(FakeCategoryRepository())
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is CategoriesUiState.Empty)
    }

    @Test
    fun `criar categoria com nome vazio gera evento de erro`() = runTest {
        val viewModel = buildViewModel(FakeCategoryRepository())

        viewModel.onCreate(name = "   ", colorIndex = 0)
        advanceUntilIdle()

        val event = viewModel.events.first()
        assertTrue(event is CategoriesEvent.ShowError)
    }

    @Test
    fun `lista removida emite evento ListNotFound (Fase 15)`() = runTest {
        val fakeListRepo = FakeListRepository(initial = fakeItemList(id = 1))
        val viewModel = buildViewModel(FakeCategoryRepository(), fakeListRepo)

        fakeListRepo.emitDeleted()
        advanceUntilIdle()

        val event = viewModel.events.first()
        assertTrue(event is CategoriesEvent.ListNotFound)
    }
}
