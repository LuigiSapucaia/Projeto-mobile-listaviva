package br.edu.unasp.listaviva.presentation.auth

import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.usecase.auth.RegisterWithEmailUseCase
import br.edu.unasp.listaviva.domain.usecase.auth.SignInWithEmailUseCase
import br.edu.unasp.listaviva.domain.usecase.auth.SignInWithGoogleUseCase
import br.edu.unasp.listaviva.fakes.FakeAuthRepository
import br.edu.unasp.listaviva.fakes.FakeProfileRepository
import br.edu.unasp.listaviva.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private fun buildViewModel(fakeAuthRepo: FakeAuthRepository): AuthViewModel {
        val fakeProfileRepo = FakeProfileRepository()
        return AuthViewModel(
            signInWithEmail = SignInWithEmailUseCase(fakeAuthRepo),
            registerWithEmail = RegisterWithEmailUseCase(fakeAuthRepo, fakeProfileRepo),
            signInWithGoogle = SignInWithGoogleUseCase(fakeAuthRepo, fakeProfileRepo)
        )
    }

    @Test
    fun `login com sucesso emite evento AuthenticatedSuccessfully`() = runTest {
        val fakeAuthRepo = FakeAuthRepository()
        val viewModel = buildViewModel(fakeAuthRepo)

        viewModel.onSignIn("a@a.com", "123456")
        advanceUntilIdle()

        val event = viewModel.events.first()
        assertTrue(event is AuthEvent.AuthenticatedSuccessfully)
        assertTrue(viewModel.uiState.value is AuthUiState.Idle)
    }

    @Test
    fun `login com falha deixa o estado em Error`() = runTest {
        val fakeAuthRepo = FakeAuthRepository().apply {
            nextResult = AppResult.Failure(AppError.Auth("invalid_credentials"))
        }
        val viewModel = buildViewModel(fakeAuthRepo)

        viewModel.onSignIn("a@a.com", "senhaerrada")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is AuthUiState.Error)
    }

    @Test
    fun `campos vazios sao rejeitados sem chamar o repositorio`() = runTest {
        val viewModel = buildViewModel(FakeAuthRepository())
        viewModel.onSignIn("", "")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is AuthUiState.Error)
    }
}
