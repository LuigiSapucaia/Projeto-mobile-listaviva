package br.edu.unasp.listaviva.domain.usecase.item

import br.edu.unasp.listaviva.fakes.FakeCategoryRepository
import br.edu.unasp.listaviva.fakes.FakeItemRepository
import br.edu.unasp.listaviva.fakes.fakeCategory
import br.edu.unasp.listaviva.fakes.fakeItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveGroupedItemsUseCaseTest {

    @Test
    fun `progresso, ordem de grupos e sem-categoria por ultimo (RN10, RN11)`() = runTest {
        val categoryA = fakeCategory(id = 1, listId = 10, sortOrder = 0) // "Limpeza"
        val categoryB = fakeCategory(id = 2, listId = 10, sortOrder = 1) // "Alimentos"

        val items = listOf(
            fakeItem(id = 1, listId = 10, categoryId = 1, isDone = true, createdAt = 100),
            fakeItem(id = 2, listId = 10, categoryId = 1, isDone = false, createdAt = 50),
            fakeItem(id = 3, listId = 10, categoryId = 2, isDone = false, createdAt = 10),
            fakeItem(id = 4, listId = 10, categoryId = null, isDone = false, createdAt = 5)
        )

        val useCase = ObserveGroupedItemsUseCase(
            itemRepository = FakeItemRepository(fixedItems = items),
            categoryRepository = FakeCategoryRepository(fixedCategories = listOf(categoryA, categoryB))
        )

        val overview = useCase(10).first()

        assertEquals(1, overview.doneCount)
        assertEquals(4, overview.totalCount)
        assertEquals(categoryA.id, overview.groups[0].category?.id)
        assertEquals(categoryB.id, overview.groups[1].category?.id)
        assertNull(overview.groups[2].category)
        assertEquals(2L, overview.groups[0].items[0].id)
        assertEquals(1L, overview.groups[0].items[1].id)
    }

    @Test
    fun `lista vazia da 0 de 0 sem dividir por zero`() = runTest {
        val useCase = ObserveGroupedItemsUseCase(FakeItemRepository(), FakeCategoryRepository())
        val overview = useCase(1).first()
        assertEquals(0, overview.doneCount)
        assertEquals(0, overview.totalCount)
        assertEquals(0, overview.groups.size)
    }
}
