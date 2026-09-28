package br.edu.unasp.listaviva.domain.usecase.list

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.fakes.FakeCategoryRepository
import br.edu.unasp.listaviva.fakes.FakeListRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateListUseCaseTest {

    @Test
    fun `nome vazio eh rejeitado antes de tocar o repositorio (RN02)`() = runTest {
        val fakeListRepo = FakeListRepository()
        val useCase = CreateListUseCase(fakeListRepo, FakeCategoryRepository())

        val result = useCase("uid1", "   ", ListTypeRegistry.MERCADO)

        assertTrue(result is AppResult.Failure)
        assertTrue(fakeListRepo.observeAllForUser("uid1").first().isEmpty())
    }

    @Test
    fun `nome com mais de 50 caracteres eh rejeitado (RN02)`() = runTest {
        val useCase = CreateListUseCase(FakeListRepository(), FakeCategoryRepository())
        assertTrue(useCase("uid1", "N".repeat(51), ListTypeRegistry.MERCADO) is AppResult.Failure)
    }

    @Test
    fun `criar lista de mercado tambem cria as 5 categorias padrao (RN07)`() = runTest {
        val fakeListRepo = FakeListRepository()
        val fakeCategoryRepo = FakeCategoryRepository()
        val useCase = CreateListUseCase(fakeListRepo, fakeCategoryRepo)

        val result = useCase("uid1", "Mercado da semana", ListTypeRegistry.MERCADO)
        val listId = (result as AppResult.Success).data

        val categories = fakeCategoryRepo.observeForList(listId).first()
        assertEquals(5, categories.size)
    }

    @Test
    fun `tipo desconhecido nao quebra, so nao cria categorias (fallback RNF10)`() = runTest {
        val fakeCategoryRepo = FakeCategoryRepository()
        val useCase = CreateListUseCase(FakeListRepository(), fakeCategoryRepo)

        val result = useCase("uid1", "Lista qualquer", "tipo-inexistente")

        assertTrue(result is AppResult.Success)
        val listId = (result as AppResult.Success).data
        assertTrue(fakeCategoryRepo.observeForList(listId).first().isEmpty())
    }
}
