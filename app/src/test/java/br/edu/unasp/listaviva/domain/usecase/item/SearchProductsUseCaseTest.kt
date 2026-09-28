package br.edu.unasp.listaviva.domain.usecase.item

import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.fakes.FakeProductSearchRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchProductsUseCaseTest {

    @Test
    fun `tipo sem busca devolve lista vazia sem chamar o repositorio`() = runTest {
        val fakeRepo = FakeProductSearchRepository()
        SearchProductsUseCase(fakeRepo)(ListTypeRegistry.FARMACIA, "dipirona")
        assertEquals(0, fakeRepo.callCount)
    }

    @Test
    fun `mercado com query em branco tambem nao chama a rede`() = runTest {
        val fakeRepo = FakeProductSearchRepository()
        SearchProductsUseCase(fakeRepo)(ListTypeRegistry.MERCADO, "   ")
        assertEquals(0, fakeRepo.callCount)
    }

    @Test
    fun `mercado com query valida chama o repositorio`() = runTest {
        val fakeRepo = FakeProductSearchRepository()
        SearchProductsUseCase(fakeRepo)(ListTypeRegistry.MERCADO, "arroz")
        assertEquals(1, fakeRepo.callCount)
    }
}
