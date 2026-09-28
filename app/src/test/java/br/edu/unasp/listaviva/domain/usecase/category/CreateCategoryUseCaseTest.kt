package br.edu.unasp.listaviva.domain.usecase.category

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.fakes.FakeCategoryRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateCategoryUseCaseTest {

    @Test
    fun `nome vazio eh rejeitado antes do repositorio`() = runTest {
        val result = CreateCategoryUseCase(FakeCategoryRepository())(listId = 1, name = "   ", colorIndex = 0, sortOrder = 0)
        assertTrue(result is AppResult.Failure)
    }

    @Test
    fun `nome com mais de 30 caracteres eh rejeitado (RN06)`() = runTest {
        val result = CreateCategoryUseCase(FakeCategoryRepository())(1, "C".repeat(31), 0, 0)
        assertTrue(result is AppResult.Failure)
    }

    @Test
    fun `nome valido e repassado ao repositorio, que aplica a unicidade`() = runTest {
        val fakeRepo = FakeCategoryRepository()
        val useCase = CreateCategoryUseCase(fakeRepo)
        useCase(1, "Limpeza", 0, 0)
        val duplicate = useCase(1, "limpeza", 1, 1)
        assertTrue(duplicate is AppResult.Failure)
    }
}
