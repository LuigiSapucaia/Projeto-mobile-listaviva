package br.edu.unasp.listaviva.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import br.edu.unasp.listaviva.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE uid = :uid")
    fun observeByUid(uid: String): Flow<UserEntity?>

    // upsert: usado em "criar perfil se não existir" e "editar perfil" (RF06)
    // — não há necessidade de distinguir insert de update neste caso.
    @Upsert
    suspend fun upsert(user: UserEntity)

    @Query("UPDATE users SET onboardingDone = 1 WHERE uid = :uid")
    suspend fun markOnboardingDone(uid: String)
}
