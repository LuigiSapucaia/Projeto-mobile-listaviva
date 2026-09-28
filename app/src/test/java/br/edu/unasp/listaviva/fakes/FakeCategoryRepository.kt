package br.edu.unasp.listaviva.fakes

import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.Category
import br.edu.unasp.listaviva.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeCategoryRepository(fixedCategories: List<Category> = emptyList()) : CategoryRepository {
    private val byList = MutableStateFlow(fixedCategories)
    private var nextId = (fixedCategories.maxOfOrNull { it.id } ?: 0) + 1
    var itemsInCategory: Int = 0

    override fun observeForList(listId: Long) = byList

    override suspend fun create(listId: Long, name: String, colorIndex: Int, sortOrder: Int): AppResult<Long> {
        if (byList.value.any { it.name.equals(name, ignoreCase = true) }) {
            return AppResult.Failure(AppError.Validation("name", "duplicate"))
        }
        val category = Category(nextId++, listId, name, colorIndex, sortOrder)
        byList.value = byList.value + category
        return AppResult.Success(category.id)
    }

    override suspend fun update(category: Category): AppResult<Unit> {
        byList.value = byList.value.map { if (it.id == category.id) category else it }
        return AppResult.Success(Unit)
    }

    override suspend fun delete(category: Category): AppResult<Unit> {
        byList.value = byList.value.filterNot { it.id == category.id }
        return AppResult.Success(Unit)
    }

    override suspend fun countItemsInCategory(categoryId: Long): Int = itemsInCategory
}

fun fakeCategory(id: Long, listId: Long, sortOrder: Int) =
    Category(id, listId, "Categoria $id", colorIndex = 0, sortOrder = sortOrder)
