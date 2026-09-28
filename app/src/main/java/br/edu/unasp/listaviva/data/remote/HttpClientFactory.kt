package br.edu.unasp.listaviva.data.remote

import br.edu.unasp.listaviva.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Fábrica do HttpClient usado por toda chamada de API externa do app.
 *
 * expectSuccess = true: faz o Ktor LANÇAR exceção em respostas 4xx/5xx,
 * em vez de devolver um objeto de resposta que precisaríamos checar na
 * mão em todo lugar — centraliza o tratamento de erro no try/catch do
 * RemoteDataSource + ErrorMapper.kt.
 */
object HttpClientFactory {

    fun create(): HttpClient = HttpClient(OkHttp) {
        expectSuccess = true

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                }
            )
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 8_000
            requestTimeoutMillis = 8_000
        }

        install(Logging) {
            level = if (BuildConfig.DEBUG) LogLevel.INFO else LogLevel.NONE
        }

        defaultRequest {
            // Pedido explícito da API pública (Fase 6): identificar o app.
            header("User-Agent", BuildConfig.PRODUCT_API_USER_AGENT)
        }
    }
}
