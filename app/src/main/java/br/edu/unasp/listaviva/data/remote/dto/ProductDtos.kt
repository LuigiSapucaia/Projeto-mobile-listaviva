package br.edu.unasp.listaviva.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Espelha o formato REAL testado na Fase 5/6 (JSON de exemplo):
 * { "code": "...", "brands": ["..."], "product_name": "..." }
 *
 * Todos os campos são opcionais/têm padrão porque o teste real mostrou
 * um hit sem "product_name" — um DTO rígido quebraria a busca inteira
 * por causa de UM resultado incompleto.
 */
@Serializable
data class ProductHitDto(
    val code: String? = null,
    val brands: List<String> = emptyList(),
    @SerialName("product_name") val productName: String? = null
)

@Serializable
data class ProductSearchResponseDto(
    val hits: List<ProductHitDto> = emptyList(),
    val page: Int = 1,
    @SerialName("page_size") val pageSize: Int = 0,
    val count: Int = 0
)
