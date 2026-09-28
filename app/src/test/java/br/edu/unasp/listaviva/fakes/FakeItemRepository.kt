package br.edu.unasp.listaviva.fakes

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.Item
import br.edu.unasp.listaviva.domain.repository.ItemRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeItemRepository(fixedItems: List<Item> = emptyList()) : ItemRepository {
    private val byList = MutableStateFlow(fixedItems)
    private var nextId = (fixedItems.maxOfOrNull { it.id } ?: 0) + 1
    var lastAdded: Item? = null

    override fun observeForList(listId: Long) = byList

    override suspend fun add(item: Item): AppResult<Long> {
        val saved = item.copy(id = nextId++)
        lastAdded = saved
        byList.value = byList.value + saved
        return AppResult.Success(saved.id)
    }

    override suspend fun update(item: Item): AppResult<Unit> {
        byList.value = byList.value.map { if (it.id == item.id) item else it }
        return AppResult.Success(Unit)
    }

    override suspend fun delete(item: Item): AppResult<Unit> {
        byList.value = byList.value.filterNot { it.id == item.id }
        return AppResult.Success(Unit)
    }

    override suspend fun setDone(id: Long, isDone: Boolean): AppResult<Unit> {
        byList.value = byList.value.map { if (it.id == id) it.copy(isDone = isDone) else it }
        return AppResult.Success(Unit)
    }
}

fun fakeItem(id: Long, listId: Long, categoryId: Long?, isDone: Boolean = false, createdAt: Long = 0) =
    Item(id, listId, categoryId, "Item $id", 1, isDone, emptyMap(), 0, createdAt)
