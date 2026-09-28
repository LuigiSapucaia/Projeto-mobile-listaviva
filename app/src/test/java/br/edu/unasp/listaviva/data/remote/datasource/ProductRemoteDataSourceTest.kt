package br.edu.unasp.listaviva.data.remote.datasource

import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.data.remote.api.ProductApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Testa o ponto onde exceções de rede viram AppError — sem tocar a internet de verdade. */
class ProductRemoteDataSourceTest {

    private fun clientWith(engine: MockEngine) = HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) { json() }
        install(HttpTimeout)
    }

    @Test
    fun `resposta 200 valida vira lista de hits`() = runTest {
        val json = """{"hits":[{"code":"1","brands":["X"],"product_name":"Arroz"}]}"""
        val engine = MockEngine { respond(json, headers = headersOf(HttpHeaders.ContentType, "application/json")) }
        val dataSource = ProductRemoteDataSource(ProductApi(clientWith(engine)))

        val result = dataSource.search("arroz")

        assertTrue(result is AppResult.Success)
        assertEquals(1, (result as AppResult.Success).data.size)
    }

    @Test
    fun `resposta 500 vira AppError Server`() = runTest {
        val engine = MockEngine { respondError(HttpStatusCode.InternalServerError) }
        val dataSource = ProductRemoteDataSource(ProductApi(clientWith(engine)))

        val result = dataSource.search("arroz")

        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Server(500), (result as AppResult.Failure).error)
    }

    @Test
    fun `json invalido vira AppError InvalidResponse`() = runTest {
        val engine = MockEngine { respond("isto não é json", headers = headersOf(HttpHeaders.ContentType, "application/json")) }
        val dataSource = ProductRemoteDataSource(ProductApi(clientWith(engine)))

        val result = dataSource.search("arroz")

        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.InvalidResponse, (result as AppResult.Failure).error)
    }
}
