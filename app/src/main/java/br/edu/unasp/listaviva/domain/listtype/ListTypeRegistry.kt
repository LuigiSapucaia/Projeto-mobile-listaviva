package br.edu.unasp.listaviva.domain.listtype

/** Uma categoria pré-criada quando uma lista deste tipo nasce (RN07). */
data class DefaultCategory(val name: String, val colorIndex: Int)

/**
 * Tudo o que diferencia um tipo de lista de outro. Adicionar um tipo novo
 * (ex.: "Filmes", no FUTURO) é criar UMA entrada aqui — nenhum DAO,
 * Repository ou tela precisa mudar (RNF10).
 */
data class ListTypeConfig(
    val id: String,
    val displayName: String,
    val defaultCategories: List<DefaultCategory>,
    val usesQuantity: Boolean,
    val hasProductSearch: Boolean,
    /** Rótulo de um campo extra opcional do tipo (ex.: "Observação" na Farmácia). Null = sem campo extra. */
    val extraFieldLabel: String? = null
)

object ListTypeRegistry {

    const val MERCADO = "mercado"
    const val FARMACIA = "farmacia"
    const val CABELO = "cabelo"

    private val types: List<ListTypeConfig> = listOf(
        ListTypeConfig(
            id = MERCADO,
            displayName = "Mercado",
            defaultCategories = listOf(
                DefaultCategory("Alimentos", 1), DefaultCategory("Bebidas", 3),
                DefaultCategory("Hortifruti", 4), DefaultCategory("Limpeza", 0),
                DefaultCategory("Higiene", 2)
            ),
            usesQuantity = true,
            hasProductSearch = true
        ),
        ListTypeConfig(
            id = FARMACIA,
            displayName = "Farmácia",
            defaultCategories = listOf(
                DefaultCategory("Medicamentos", 0), DefaultCategory("Vitaminas", 1),
                DefaultCategory("Higiene e cuidados", 2), DefaultCategory("Primeiros socorros", 5)
            ),
            usesQuantity = true,
            hasProductSearch = false,
            extraFieldLabel = "Observação"
        ),
        ListTypeConfig(
            id = CABELO,
            displayName = "Produtos de cabelo",
            defaultCategories = listOf(
                DefaultCategory("Shampoo", 6), DefaultCategory("Condicionador", 7),
                DefaultCategory("Tratamento", 6), DefaultCategory("Finalizador", 7),
                DefaultCategory("Acessórios", 3)
            ),
            usesQuantity = true,
            hasProductSearch = false
        )
    )

    /** Tipo de segurança para um typeId corrompido ou removido — nunca lança exceção (RNF09/RNF10). */
    private val FALLBACK = ListTypeConfig(
        id = "personalizada",
        displayName = "Personalizada",
        defaultCategories = emptyList(),
        usesQuantity = true,
        hasProductSearch = false
    )

    fun all(): List<ListTypeConfig> = types

    fun resolve(typeId: String): ListTypeConfig =
        types.firstOrNull { it.id == typeId } ?: FALLBACK
}
