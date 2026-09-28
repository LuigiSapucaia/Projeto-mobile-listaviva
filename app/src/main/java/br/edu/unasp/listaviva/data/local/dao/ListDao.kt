package br.edu.unasp.listaviva.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.unasp.listaviva.data.local.entity.ItemListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ListDao {

    @Query("SELECT * FROM lists WHERE ownerUid = :ownerUid ORDER BY updatedAt DESC")
    fun observeAllForUser(ownerUid: String): Flow<List<ItemListEntity>>

    @Query("SELECT * FROM lists WHERE id = :id")
    fun observeById(id: Long): Flow<ItemListEntity?>

    // insert() devolve o id gerado — necessário para CreateListUseCase (Fase 11)
    // criar as categorias padrão logo em seguida (RN07).
    @Insert
    suspend fun insert(list: ItemListEntity): Long

    @Update
    suspend fun update(list: ItemListEntity)

    // Excluir a lista dispara, por causa da FK CASCADE, a exclusão
    // automática de suas categorias e itens no próprio SQLite (RN09).
    @Delete
    suspend fun delete(list: ItemListEntity)
}
