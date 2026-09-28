package br.edu.unasp.listaviva.core

/**
 * Todo erro do app cai em uma destas categorias. A UI decide a mensagem
 * a partir do TIPO do erro, nunca a partir de texto de exceção (RNF09 —
 * nenhum stack trace chega à tela).
 */
sealed class AppError {
    data object Network : AppError()
    data object Timeout : AppError()
    data class Server(val code: Int) : AppError()
    data object InvalidResponse : AppError()
    data object Database : AppError()
    data class Auth(val reason: String) : AppError()
    data class Validation(val field: String, val reason: String) : AppError()
    data object Unknown : AppError()
}
