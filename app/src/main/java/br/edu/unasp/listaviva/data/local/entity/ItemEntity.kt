package br.edu.unasp.listaviva.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Um item dentro de uma lista (RF12–RF16, RF20).
 *
 * [categoryId] é anulável e usa SET NULL: excluir uma categoria não pode
 * apagar os itens dela (RN08). [extras] guarda os campos que variam por
 * tipo de lista — é um Map em Kotlin; Converters.kt sabe transformar isso
 * em texto para o SQLite entender, e de volta.
 */
@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = ItemListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("listId"),
        Index("categoryId")
    ]
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listId: Long,
    val categoryId: Long?,
    val name: String,
    val quantity: Int = 1,
    val isDone: Boolean = false,
    val extras: Map<String, String> = emptyMap(),
    val sortOrder: Int = 0,
    val createdAt: Long
)
