package br.edu.unasp.listaviva.presentation.lists

import br.edu.unasp.listaviva.domain.model.AuthSession
import br.edu.unasp.listaviva.domain.usecase.auth.ObserveCurrentUidUseCase
import br.edu.unasp.listaviva.fakes.FakeAuthRepository
import br.edu.unasp.listaviva.fakes.FakeListRepository
import br.edu.unasp.listaviva.fakes.fakeItemList
import br.edu.unasp.listaviva.testutil.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ListsViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `sem listas o estado e Empty`() = runTest {
        val fakeAuthRepo = FakeAuthRepository().apply { session.value = AuthSession("uid1", "a@a.com", "Nome", null) }
        val viewModel = ListsViewModel(ObserveCurrentUidUseCase(fakeAuthRepo), FakeListRepository())
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is ListsUiState.Empty)
    }

    @Test
    fun `com uma lista o estado e Content`() = runTest {
        val fakeAuthRepo = FakeAuthRepository().apply { session.value = AuthSession("uid1", "a@a.com", "Nome", null) }
        val fakeListRepo = FakeListRepository(initial = fakeItemList(id = 1))
        val viewModel = ListsViewModel(ObserveCurrentUidUseCase(fakeAuthRepo), fakeListRepo)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is ListsUiState.Content && state.lists.size == 1)
    }
}
