package br.edu.unasp.listaviva.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import br.edu.unasp.listaviva.data.local.entity.PreferredTypeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PreferredTypeDao {

    @Query("SELECT typeId FROM user_preferred_types WHERE uid = :uid")
    fun observeTypeIdsForUser(uid: String): Flow<List<String>>

    @Insert
    suspend fun insertAll(preferences: List<PreferredTypeEntity>)

    @Query("DELETE FROM user_preferred_types WHERE uid = :uid")
    suspend fun deleteAllForUser(uid: String)

    /**
     * Substitui o conjunto inteiro de preferências de uma vez (RF05).
     * @Transaction garante que "apagar tudo" e "inserir o novo conjunto"
     * aconteçam como uma unidade só.
     */
    @Transaction
    suspend fun replaceAll(uid: String, typeIds: List<String>) {
        deleteAllForUser(uid)
        insertAll(typeIds.map { PreferredTypeEntity(uid, it) })
    }
}
