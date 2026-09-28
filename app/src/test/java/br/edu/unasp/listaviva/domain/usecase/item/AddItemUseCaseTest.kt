package br.edu.unasp.listaviva.domain.usecase.item

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.ProductSuggestion
import br.edu.unasp.listaviva.fakes.FakeItemRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class AddItemUseCaseTest {

    private val fakeRepo = FakeItemRepository()
    private val useCase = AddItemUseCase(fakeRepo)

    @Test
    fun `nome vazio eh rejeitado (RN04)`() = runTest {
        assertTrue(useCase(listId = 1, categoryId = null, name = "   ", quantity = 1) is AppResult.Failure)
    }

    @Test
    fun `quantidade fora de 1 a 999 eh rejeitada (RN05)`() = runTest {
        assertTrue(useCase(listId = 1, categoryId = null, name = "Arroz", quantity = 0) is AppResult.Failure)
    }

    @Test
    fun `item valido e sugestao viram extras brand e barcode`() = runTest {
        val suggestion = ProductSuggestion("Arroz Integral", "Brilhante", "123")
        val result = useCase(listId = 1, categoryId = null, name = "Arroz Integral", quantity = 2, chosenSuggestion = suggestion)

        assertTrue(result is AppResult.Success)
        val saved = fakeRepo.lastAdded!!
        assertTrue(saved.extras["brand"] == "Brilhante" && saved.extras["barcode"] == "123")
    }
}
