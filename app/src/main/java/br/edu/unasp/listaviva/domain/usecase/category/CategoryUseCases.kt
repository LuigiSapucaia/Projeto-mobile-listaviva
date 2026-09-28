package br.edu.unasp.listaviva.domain.usecase.category

import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.Category
import br.edu.unasp.listaviva.domain.repository.CategoryRepository

/** RN06 (unicidade) já é garantida pelo Repository/banco; aqui validamos o tamanho do nome. */
class CreateCategoryUseCase(private val categoryRepository: CategoryRepository) {
    suspend operator fun invoke(listId: Long, name: String, colorIndex: Int, sortOrder: Int): AppResult<Long> {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || trimmed.length > 30) {
            return AppResult.Failure(AppError.Validation("name", "invalid_length"))
        }
        return categoryRepository.create(listId, trimmed, colorIndex, sortOrder)
    }
}

/** Usada pela UI antes de abrir o diálogo de confirmação, para montar "N itens ficarão sem categoria" (RN08). */
class CountItemsInCategoryUseCase(private val categoryRepository: CategoryRepository) {
    suspend operator fun invoke(categoryId: Long): Int =
        categoryRepository.countItemsInCategory(categoryId)
}

/**
 * A exclusão em si é simples: o SET NULL da FK (Fase 8) já garante a RN08
 * no banco. Existe por simetria com CreateCategoryUseCase, mantendo a
 * tela sempre chamando UseCases, nunca o Repository direto.
 */
class DeleteCategoryUseCase(private val categoryRepository: CategoryRepository) {
    suspend operator fun invoke(category: Category): AppResult<Unit> =
        categoryRepository.delete(category)
}
