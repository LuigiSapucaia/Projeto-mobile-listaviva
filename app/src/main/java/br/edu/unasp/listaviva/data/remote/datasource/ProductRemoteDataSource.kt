package br.edu.unasp.listaviva.data.remote.datasource

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.data.remote.api.ProductApi
import br.edu.unasp.listaviva.data.remote.dto.ProductHitDto
import br.edu.unasp.listaviva.data.remote.toAppError
import kotlinx.coroutines.CancellationException

/**
 * Única fronteira entre "o mundo pode dar errado" (rede) e o resto do
 * app, que só enxerga AppResult. Nenhuma exceção do Ktor escapa daqui.
 */
class ProductRemoteDataSource(private val api: ProductApi) {

    suspend fun search(query: String): AppResult<List<ProductHitDto>> =
        try {
            val response = api.search(query)
            AppResult.Success(response.hits)
        } catch (e: CancellationException) {
            // Fase 15: fechar o sheet no meio da busca deve CANCELAR a
            // corrotina, não virar um "erro" para o usuário.
            throw e
        } catch (e: Exception) {
            AppResult.Failure(e.toAppError())
        }
}
