package br.edu.unasp.listaviva.domain.usecase.profile

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.User
import br.edu.unasp.listaviva.fakes.FakeProfileRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateProfileUseCaseTest {

    private val fakeRepo = FakeProfileRepository()
    private val useCase = UpdateProfileUseCase(fakeRepo)
    private fun user(name: String) = User("uid1", name, "a@a.com", null, "#000", true)

    @Test
    fun `nome vazio eh rejeitado (RN15)`() = runTest {
        assertTrue(useCase(user("   ")) is AppResult.Failure)
    }

    @Test
    fun `nome com espacos extras eh salvo aparado (trim)`() = runTest {
        useCase(user("  Maria  "))
        assertEquals("Maria", fakeRepo.lastUpdated?.displayName)
    }
}
