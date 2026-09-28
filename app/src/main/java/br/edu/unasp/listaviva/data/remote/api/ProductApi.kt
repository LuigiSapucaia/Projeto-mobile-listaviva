package br.edu.unasp.listaviva.data.remote.api

import br.edu.unasp.listaviva.BuildConfig
import br.edu.unasp.listaviva.data.remote.dto.ProductSearchResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.HttpResponse

/**
 * Chamada crua ao endpoint documentado na Fase 6 (GET /search).
 * Não trata erro aqui — quem trata é o RemoteDataSource, que envolve
 * esta chamada num try/catch.
 */
class ProductApi(private val client: HttpClient) {

    suspend fun search(query: String): ProductSearchResponseDto {
        val response: HttpResponse = client.get(BuildConfig.PRODUCT_API_BASE_URL + "/search") {
            parameter("q", query)
            parameter("langs", "pt")
            parameter("page_size", 10)
            parameter("fields", "code,product_name,brands")
        }
        return response.body()
    }
}
