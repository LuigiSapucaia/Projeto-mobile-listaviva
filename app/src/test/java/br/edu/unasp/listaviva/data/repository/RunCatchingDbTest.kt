package br.edu.unasp.listaviva.data.repository

import br.edu.unasp.listaviva.core.AppResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** Prova a correção da Fase 15: cancelamento nunca deve virar AppResult.Failure. */
class RunCatchingDbTest {

    @Test
    fun `CancellationException e relancada, nao convertida em Failure`() {
        assertThrows(CancellationException::class.java) {
            runCatchingDb<Unit> { throw CancellationException("cancelado de propósito") }
        }
    }

    @Test
    fun `outras excecoes viram AppResult Failure Database`() = runTest {
        val result = runCatchingDb<Unit> { throw IllegalStateException("banco fechado") }
        assertTrue(result is AppResult.Failure)
    }
}
