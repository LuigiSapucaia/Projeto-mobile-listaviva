package br.edu.unasp.listaviva.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.unasp.listaviva.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query("SELECT * FROM categories WHERE listId = :listId ORDER BY sortOrder ASC")
    fun observeForList(listId: Long): Flow<List<CategoryEntity>>

    /**
     * @Insert simples (não @Upsert) DE PROPÓSITO: se [category.nameNormalized]
     * já existir na mesma lista, o índice único faz o SQLite lançar
     * SQLiteConstraintException, capturada em CategoryRepositoryImpl e
     * traduzida para AppError.Validation (RN06).
     */
    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    // Excluir a categoria NÃO apaga os itens dela: a FK é SET NULL
    // (ver ItemEntity), então os itens ficam com categoryId = null (RN08).
    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("SELECT COUNT(*) FROM items WHERE categoryId = :categoryId")
    suspend fun countItemsIn(categoryId: Long): Int
}
