package br.edu.unasp.listaviva.data.repository

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.data.local.dao.ListDao
import br.edu.unasp.listaviva.data.local.entity.ItemListEntity
import br.edu.unasp.listaviva.data.mapper.toDomain
import br.edu.unasp.listaviva.data.mapper.toEntity
import br.edu.unasp.listaviva.domain.model.ItemList
import br.edu.unasp.listaviva.domain.repository.ListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ListRepositoryImpl(private val listDao: ListDao) : ListRepository {

    override fun observeAllForUser(ownerUid: String): Flow<List<ItemList>> =
        listDao.observeAllForUser(ownerUid).map { it.map(ItemListEntity::toDomain) }

    override fun observeById(id: Long): Flow<ItemList?> =
        listDao.observeById(id).map { it?.toDomain() }

    override suspend fun create(ownerUid: String, name: String, typeId: String): AppResult<Long> =
        runCatchingDb {
            val now = System.currentTimeMillis()
            listDao.insert(ItemListEntity(ownerUid = ownerUid, name = name, typeId = typeId, createdAt = now, updatedAt = now))
        }

    override suspend fun rename(list: ItemList, newName: String): AppResult<Unit> =
        runCatchingDb {
            listDao.update(list.copy(name = newName, updatedAt = System.currentTimeMillis()).toEntity())
        }

    override suspend fun delete(list: ItemList): AppResult<Unit> =
        runCatchingDb { listDao.delete(list.toEntity()) } // dispara CASCADE (RN09)
}
