package br.edu.unasp.listaviva.data.repository

import android.database.sqlite.SQLiteConstraintException
import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.data.local.dao.CategoryDao
import br.edu.unasp.listaviva.data.local.entity.CategoryEntity
import br.edu.unasp.listaviva.data.mapper.toDomain
import br.edu.unasp.listaviva.data.mapper.toEntity
import br.edu.unasp.listaviva.domain.model.Category
import br.edu.unasp.listaviva.domain.repository.CategoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

class CategoryRepositoryImpl(private val categoryDao: CategoryDao) : CategoryRepository {

    override fun observeForList(listId: Long): Flow<List<Category>> =
        categoryDao.observeForList(listId).map { it.map(CategoryEntity::toDomain) }

    override suspend fun create(listId: Long, name: String, colorIndex: Int, sortOrder: Int): AppResult<Long> =
        try {
            val normalized = name.trim().lowercase(Locale.getDefault())
            val id = categoryDao.insert(
                CategoryEntity(
                    listId = listId, name = name.trim(), nameNormalized = normalized,
                    colorIndex = colorIndex, sortOrder = sortOrder, createdAt = System.currentTimeMillis()
                )
            )
            AppResult.Success(id)
        } catch (e: SQLiteConstraintException) {
            // É AQUI que a RN06 vira uma mensagem tratável, não um crash (RNF09).
            AppResult.Failure(AppError.Validation(field = "name", reason = "duplicate"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Correção da Fase 15: qualquer OUTRA exceção do banco também
            // precisa virar AppResult, não subir crua.
            AppResult.Failure(AppError.Database)
        }

    override suspend fun update(category: Category): AppResult<Unit> = try {
        val normalized = category.name.trim().lowercase(Locale.getDefault())
        categoryDao.update(category.toEntity(normalized, createdAt = System.currentTimeMillis()))
        AppResult.Success(Unit)
    } catch (e: SQLiteConstraintException) {
        AppResult.Failure(AppError.Validation(field = "name", reason = "duplicate"))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppResult.Failure(AppError.Database)
    }

    override suspend fun delete(category: Category): AppResult<Unit> =
        runCatchingDb { categoryDao.delete(category.toEntity(nameNormalized = "", createdAt = 0)) }

    override suspend fun countItemsInCategory(categoryId: Long): Int =
        categoryDao.countItemsIn(categoryId)
}
