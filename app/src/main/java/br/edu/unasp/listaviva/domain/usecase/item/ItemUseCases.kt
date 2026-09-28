package br.edu.unasp.listaviva.domain.usecase.item

import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.domain.model.Category
import br.edu.unasp.listaviva.domain.model.Item
import br.edu.unasp.listaviva.domain.model.ProductSuggestion
import br.edu.unasp.listaviva.domain.repository.CategoryRepository
import br.edu.unasp.listaviva.domain.repository.ItemRepository
import br.edu.unasp.listaviva.domain.repository.ProductSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * RN04 (nome 1–80) + RN05 (quantidade 1–999, padrão 1). Se o item veio de
 * uma sugestão de busca (RF20), copiamos brand/barcode para extras.
 */
class AddItemUseCase(private val itemRepository: ItemRepository) {

    suspend operator fun invoke(
        listId: Long,
        categoryId: Long?,
        name: String,
        quantity: Int,
        extraFieldValue: String? = null,
        chosenSuggestion: ProductSuggestion? = null
    ): AppResult<Long> {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || trimmedName.length > 80) {
            return AppResult.Failure(AppError.Validation("name", "invalid_length"))
        }
        if (quantity !in 1..999) {
            return AppResult.Failure(AppError.Validation("quantity", "out_of_range"))
        }

        val extras = buildMap {
            chosenSuggestion?.brand?.let { put("brand", it) }
            chosenSuggestion?.barcode?.let { put("barcode", it) }
            extraFieldValue?.takeIf { it.isNotBlank() }?.let { put("note", it) }
        }

        return itemRepository.add(
            Item(
                id = 0, listId = listId, categoryId = categoryId, name = trimmedName,
                quantity = quantity, isDone = false, extras = extras, sortOrder = 0,
                createdAt = System.currentTimeMillis()
            )
        )
    }
}

/** category == null identifica o grupo virtual "Sem categoria" (RN08 na exibição). */
data class ItemGroup(val category: Category?, val items: List<Item>)

data class ItemsOverview(val doneCount: Int, val totalCount: Int, val groups: List<ItemGroup>)

/**
 * RN10 (progresso, sem dividir por zero) + RN11 (grupos na ordem das
 * categorias; pendentes antes de concluídos; grupos vazios não aparecem).
 */
class ObserveGroupedItemsUseCase(
    private val itemRepository: ItemRepository,
    private val categoryRepository: CategoryRepository
) {
    operator fun invoke(listId: Long): Flow<ItemsOverview> =
        combine(
            itemRepository.observeForList(listId),
            categoryRepository.observeForList(listId)
        ) { items, categories ->
            val doneCount = items.count { it.isDone }

            val itemsByCategory = items.groupBy { it.categoryId }
            val sortedCategories = categories.sortedBy { it.sortOrder }

            val groups = buildList {
                sortedCategories.forEach { category ->
                    val categoryItems = itemsByCategory[category.id].orEmpty()
                    if (categoryItems.isNotEmpty()) {
                        add(ItemGroup(category, sortWithinGroup(categoryItems)))
                    }
                }
                val uncategorized = itemsByCategory[null].orEmpty()
                if (uncategorized.isNotEmpty()) {
                    add(ItemGroup(category = null, items = sortWithinGroup(uncategorized)))
                }
            }

            ItemsOverview(doneCount = doneCount, totalCount = items.size, groups = groups)
        }

    /** Pendentes primeiro, concluídos depois; desempate por ordem de criação (RN11). */
    private fun sortWithinGroup(items: List<Item>): List<Item> =
        items.sortedWith(compareBy({ it.isDone }, { it.createdAt }))
}

/**
 * RF20, restrito a tipos com hasProductSearch = true (só Mercado).
 * Se o tipo não tem fonte, devolve lista vazia SEM tocar a rede.
 */
class SearchProductsUseCase(private val productSearchRepository: ProductSearchRepository) {

    suspend operator fun invoke(typeId: String, query: String): AppResult<List<ProductSuggestion>> {
        val config = ListTypeRegistry.resolve(typeId)
        if (!config.hasProductSearch || query.isBlank()) {
            return AppResult.Success(emptyList())
        }
        return productSearchRepository.search(query.trim())
    }
}
