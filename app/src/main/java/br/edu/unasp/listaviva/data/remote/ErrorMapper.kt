package br.edu.unasp.listaviva.data.remote

import br.edu.unasp.listaviva.core.AppError
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.serialization.SerializationException
import java.io.IOException

/**
 * Único lugar do app que sabe traduzir uma exceção do Ktor em AppError.
 * Se amanhã trocarmos de engine HTTP, só este arquivo muda.
 */
fun Throwable.toAppError(): AppError = when {
    this is HttpRequestTimeoutException ||
            this is ConnectTimeoutException ||
            this is SocketTimeoutException -> AppError.Timeout

    this is ClientRequestException -> AppError.Server(response.status.value)
    this is ServerResponseException -> AppError.Server(response.status.value)

    // O Ktor embrulha erros de JSON numa JsonConvertException, que NÃO é uma
    // SerializationException — a original vem como "causa". Por isso olhamos
    // a cadeia de causas inteira, não só o tipo da exceção de cima.
    hasCause<SerializationException>() -> AppError.InvalidResponse

    this is IOException -> AppError.Network

    else -> AppError.Unknown
}

private inline fun <reified T : Throwable> Throwable.hasCause(): Boolean =
    generateSequence(this) { it.cause }.any { it is T }