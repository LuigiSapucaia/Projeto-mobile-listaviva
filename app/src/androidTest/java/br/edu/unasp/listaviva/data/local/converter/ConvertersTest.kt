package br.edu.unasp.listaviva.data.local.converter

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * NOTA (Fase 16): tecnicamente este teste é unitário puro (não usa
 * Room nem Context) e poderia viver em src/test — mantido aqui junto
 * dos demais testes de data/local por proximidade temática. Ver
 * Diário de IA para a discussão sobre essa escolha de pasta.
 */
class ConvertersTest {

    private val converters = Converters()

    @Test
    fun mapa_vazio_vira_JSON_vazio_e_volta_vazio() {
        val json = converters.fromExtras(emptyMap())
        assertEquals(emptyMap<String, String>(), converters.toExtras(json))
    }

    @Test
    fun mapa_com_brand_e_barcode_sobrevive_ao_round_trip() {
        val original = mapOf("brand" to "Arroz Brilhante", "barcode" to "7896800777715")
        val json = converters.fromExtras(original)
        assertEquals(original, converters.toExtras(json))
    }

    @Test
    fun json_corrompido_nao_derruba_a_leitura() {
        assertEquals(emptyMap<String, String>(), converters.toExtras("{isso não é json"))
    }
}
