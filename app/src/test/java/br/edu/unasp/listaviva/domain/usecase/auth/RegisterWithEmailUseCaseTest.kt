package br.edu.unasp.listaviva.domain.usecase.auth

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.fakes.FakeAuthRepository
import br.edu.unasp.listaviva.fakes.FakeProfileRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterWithEmailUseCaseTest {

    private val useCase = RegisterWithEmailUseCase(FakeAuthRepository(), FakeProfileRepository())

    @Test
    fun `nome vazio eh rejeitado (RN15)`() = runTest {
        assertTrue(useCase("   ", "a@a.com", "123456") is AppResult.Failure)
    }

    @Test
    fun `nome com mais de 40 caracteres eh rejeitado (RN15)`() = runTest {
        assertTrue(useCase("N".repeat(41), "a@a.com", "123456") is AppResult.Failure)
    }

    @Test
    fun `email sem arroba eh rejeitado (RN13)`() = runTest {
        assertTrue(useCase("Nome", "email-invalido", "123456") is AppResult.Failure)
    }

    @Test
    fun `senha com menos de 6 caracteres eh rejeitada (RN13)`() = runTest {
        assertTrue(useCase("Nome", "a@a.com", "123") is AppResult.Failure)
    }

    @Test
    fun `dados validos criam sessao e perfil`() = runTest {
        assertTrue(useCase("Nome Válido", "a@a.com", "123456") is AppResult.Success)
    }
}
