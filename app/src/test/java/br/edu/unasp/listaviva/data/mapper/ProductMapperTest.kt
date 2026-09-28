package br.edu.unasp.listaviva.data.mapper

import br.edu.unasp.listaviva.data.remote.dto.ProductHitDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductMapperTest {

    @Test
    fun `hit sem product_name eh descartado`() {
        val hits = listOf(ProductHitDto(code = "123", brands = listOf("Choco Arroz"), productName = null))
        assertEquals(emptyList<Any>(), hits.toProductSuggestions())
    }

    @Test
    fun `hit valido vira ProductSuggestion com a primeira marca`() {
        val hits = listOf(ProductHitDto(code = "7896800777715", brands = listOf("Arroz Brilhante"), productName = "Arroz Integral"))
        val result = hits.toProductSuggestions().single()
        assertEquals("Arroz Integral", result.name)
        assertEquals("Arroz Brilhante", result.brand)
        assertEquals("7896800777715", result.barcode)
    }

    @Test
    fun `hit sem marca tem brand nulo, nao quebra`() {
        val hits = listOf(ProductHitDto(code = "1", brands = emptyList(), productName = "Arroz"))
        assertNull(hits.toProductSuggestions().single().brand)
    }
}
