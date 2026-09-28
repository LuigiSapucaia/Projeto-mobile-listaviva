package br.edu.unasp.listaviva.data.repository

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.data.local.dao.ItemDao
import br.edu.unasp.listaviva.data.local.entity.ItemEntity
import br.edu.unasp.listaviva.data.mapper.toDomain
import br.edu.unasp.listaviva.data.mapper.toEntity
import br.edu.unasp.listaviva.domain.model.Item
import br.edu.unasp.listaviva.domain.repository.ItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ItemRepositoryImpl(private val itemDao: ItemDao) : ItemRepository {

    override fun observeForList(listId: Long): Flow<List<Item>> =
        itemDao.observeForList(listId).map { it.map(ItemEntity::toDomain) }

    override suspend fun add(item: Item): AppResult<Long> =
        runCatchingDb { itemDao.insert(item.toEntity()) }

    override suspend fun update(item: Item): AppResult<Unit> =
        runCatchingDb { itemDao.update(item.toEntity()) }

    override suspend fun delete(item: Item): AppResult<Unit> =
        runCatchingDb { itemDao.delete(item.toEntity()) }

    override suspend fun setDone(id: Long, isDone: Boolean): AppResult<Unit> =
        runCatchingDb { itemDao.setDone(id, isDone) }
}
