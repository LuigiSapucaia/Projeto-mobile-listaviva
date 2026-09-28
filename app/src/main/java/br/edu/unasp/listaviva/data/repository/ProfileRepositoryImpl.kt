package br.edu.unasp.listaviva.data.repository

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.data.local.dao.PreferredTypeDao
import br.edu.unasp.listaviva.data.local.dao.UserDao
import br.edu.unasp.listaviva.data.local.entity.UserEntity
import br.edu.unasp.listaviva.data.mapper.toDomain
import br.edu.unasp.listaviva.data.mapper.toEntity
import br.edu.unasp.listaviva.domain.model.User
import br.edu.unasp.listaviva.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ProfileRepositoryImpl(
    private val userDao: UserDao,
    private val preferredTypeDao: PreferredTypeDao
) : ProfileRepository {

    override fun observeProfile(uid: String): Flow<User?> =
        userDao.observeByUid(uid).map { it?.toDomain() }

    override suspend fun ensureProfile(
        uid: String, displayName: String, email: String, photoUrl: String?
    ): AppResult<Unit> = runCatchingDb {
        val existing = userDao.observeByUid(uid).first()
        if (existing == null) {
            userDao.upsert(
                UserEntity(
                    uid = uid, displayName = displayName, email = email, photoUrl = photoUrl,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun updateProfile(user: User): AppResult<Unit> = runCatchingDb {
        userDao.upsert(user.toEntity(createdAt = System.currentTimeMillis()))
    }

    override fun observePreferredTypes(uid: String): Flow<List<String>> =
        preferredTypeDao.observeTypeIdsForUser(uid)

    override suspend fun savePreferredTypes(uid: String, typeIds: List<String>): AppResult<Unit> =
        runCatchingDb { preferredTypeDao.replaceAll(uid, typeIds) }

    override suspend fun markOnboardingDone(uid: String): AppResult<Unit> =
        runCatchingDb { userDao.markOnboardingDone(uid) }
}
