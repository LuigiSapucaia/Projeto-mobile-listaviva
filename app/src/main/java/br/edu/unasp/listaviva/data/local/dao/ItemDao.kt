package br.edu.unasp.listaviva.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.unasp.listaviva.data.local.entity.ItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {

    // Devolve a lista PLANA, sem agrupar por categoria: agrupar e ordenar
    // (RN10/RN11) é regra de negócio e fica no ObserveGroupedItemsUseCase
    // (Fase 11), não aqui.
    @Query("SELECT * FROM items WHERE listId = :listId")
    fun observeForList(listId: Long): Flow<List<ItemEntity>>

    @Insert
    suspend fun insert(item: ItemEntity): Long

    @Update
    suspend fun update(item: ItemEntity)

    @Delete
    suspend fun delete(item: ItemEntity)

    @Query("UPDATE items SET isDone = :isDone WHERE id = :id")
    suspend fun setDone(id: Long, isDone: Boolean)

    @Query("SELECT COUNT(*) FROM items WHERE listId = :listId")
    suspend fun countTotal(listId: Long): Int

    @Query("SELECT COUNT(*) FROM items WHERE listId = :listId AND isDone = 1")
    suspend fun countDone(listId: Long): Int
}
