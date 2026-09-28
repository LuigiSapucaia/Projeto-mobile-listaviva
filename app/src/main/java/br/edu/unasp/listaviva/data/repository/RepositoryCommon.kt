package br.edu.unasp.listaviva.data.repository

import android.database.sqlite.SQLiteException
import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import kotlinx.coroutines.CancellationException

/**
 * Helper reaproveitado por todos os repositórios locais. Relança
 * CancellationException ANTES de qualquer outro tratamento (correção da
 * Fase 15): sem isso, cancelar uma corrotina no meio de uma operação de
 * Room seria convertido em AppResult.Failure(Database) por engano.
 */
internal inline fun <T> runCatchingDb(block: () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: SQLiteException) {
    AppResult.Failure(AppError.Database)
} catch (e: Exception) {
    AppResult.Failure(AppError.Database)
}
