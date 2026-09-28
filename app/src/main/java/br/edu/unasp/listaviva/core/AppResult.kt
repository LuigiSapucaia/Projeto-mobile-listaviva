package br.edu.unasp.listaviva.core

/**
 * Substitui o uso de exceções soltas entre as camadas. Um Repository
 * NUNCA lança exceção para cima — ele captura o que der errado e devolve
 * Failure(AppError). Isso obriga cada UseCase/ViewModel a decidir o que
 * fazer com o erro, em vez de deixá-lo se propagar sem controle.
 */
sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Failure(val error: AppError) : AppResult<Nothing>()
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}

inline fun <T> AppResult<T>.onSuccess(action: (T) -> Unit): AppResult<T> {
    if (this is AppResult.Success) action(data)
    return this
}

inline fun <T> AppResult<T>.onFailure(action: (AppError) -> Unit): AppResult<T> {
    if (this is AppResult.Failure) action(error)
    return this
}
