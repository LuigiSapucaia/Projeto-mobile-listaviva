package br.edu.unasp.listaviva.domain.listtype

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ListTypeRegistryTest {

    @Test
    fun `tipo desconhecido cai no fallback, nunca lanca excecao`() {
        val config = ListTypeRegistry.resolve("tipo-que-nao-existe")
        assertEquals("personalizada", config.id)
        assertTrue(config.defaultCategories.isEmpty())
    }

    @Test
    fun `apenas mercado tem busca de produto`() {
        assertTrue(ListTypeRegistry.resolve(ListTypeRegistry.MERCADO).hasProductSearch)
        assertTrue(!ListTypeRegistry.resolve(ListTypeRegistry.FARMACIA).hasProductSearch)
        assertTrue(!ListTypeRegistry.resolve(ListTypeRegistry.CABELO).hasProductSearch)
    }

    @Test
    fun `farmacia tem campo extra, mercado e cabelo nao`() {
        assertEquals("Observação", ListTypeRegistry.resolve(ListTypeRegistry.FARMACIA).extraFieldLabel)
        assertEquals(null, ListTypeRegistry.resolve(ListTypeRegistry.MERCADO).extraFieldLabel)
    }
}
