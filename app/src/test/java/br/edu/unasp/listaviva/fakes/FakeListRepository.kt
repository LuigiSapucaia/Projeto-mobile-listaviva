package br.edu.unasp.listaviva.fakes

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.ItemList
import br.edu.unasp.listaviva.domain.repository.ListRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeListRepository(initial: ItemList? = null) : ListRepository {
    private val byId = MutableStateFlow(initial)
    private val all = MutableStateFlow(listOfNotNull(initial))
    private var nextId = (initial?.id ?: 0) + 1

    override fun observeAllForUser(ownerUid: String) = all
    override fun observeById(id: Long) = byId

    override suspend fun create(ownerUid: String, name: String, typeId: String): AppResult<Long> {
        val list = ItemList(nextId++, ownerUid, name, typeId, 0, 0)
        byId.value = list
        all.value = all.value + list
        return AppResult.Success(list.id)
    }

    override suspend fun rename(list: ItemList, newName: String): AppResult<Unit> {
        byId.value = list.copy(name = newName)
        return AppResult.Success(Unit)
    }

    override suspend fun delete(list: ItemList): AppResult<Unit> {
        byId.value = null
        all.value = all.value.filterNot { it.id == list.id }
        return AppResult.Success(Unit)
    }

    /** Simula outra tela excluindo a lista enquanto esta é observada (Fase 15). */
    fun emitDeleted() { byId.value = null }
}

fun fakeItemList(id: Long) = ItemList(id, "uid1", "Lista teste", "mercado", 0, 0)
