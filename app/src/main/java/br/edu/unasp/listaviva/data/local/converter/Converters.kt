package br.edu.unasp.listaviva.data.local.converter

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Ensina o Room a guardar um Map<String, String> como uma única coluna
 * de texto (JSON) e a reconstruí-lo na leitura.
 *
 * Por que isso existe: sem isso, "extras" exigiria uma coluna por campo
 * (brand, barcode, note...), e cada tipo de lista novo pediria uma
 * migração de schema. Com o Map + JSON, um tipo novo com campos próprios
 * não toca no banco (RNF10) — o preço é não conseguir filtrar/ordenar
 * por esses campos, o que o MVP não precisa.
 */
class Converters {

    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromExtras(extras: Map<String, String>): String =
        json.encodeToString(extras)

    @TypeConverter
    fun toExtras(raw: String): Map<String, String> =
        if (raw.isBlank()) {
            emptyMap()
        } else {
            runCatching { json.decodeFromString<Map<String, String>>(raw) }
                .getOrDefault(emptyMap())
            // .getOrDefault, não !!: um JSON corrompido não pode derrubar
            // a leitura da lista inteira (RNF09 — robustez).
        }
}
