package br.edu.unasp.listaviva.domain.usecase.list

import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.domain.repository.CategoryRepository
import br.edu.unasp.listaviva.domain.repository.ListRepository

/**
 * RN02 (nome 1–50 caracteres) + RN07 (categorias padrão do tipo).
 * É esta classe, e não o ListRepository, que sabe que "criar uma lista"
 * é na verdade duas operações relacionadas.
 */
class CreateListUseCase(
    private val listRepository: ListRepository,
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(ownerUid: String, name: String, typeId: String): AppResult<Long> {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || trimmedName.length > 50) {
            return AppResult.Failure(AppError.Validation("name", "invalid_length"))
        }

        val createResult = listRepository.create(ownerUid, trimmedName, typeId)
        if (createResult is AppResult.Failure) return createResult
        val listId = (createResult as AppResult.Success).data

        val config = ListTypeRegistry.resolve(typeId)
        config.defaultCategories.forEachIndexed { index, default ->
            categoryRepository.create(listId, default.name, default.colorIndex, sortOrder = index)
        }

        return AppResult.Success(listId)
    }
}
