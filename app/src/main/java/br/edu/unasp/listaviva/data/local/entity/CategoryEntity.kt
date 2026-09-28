package br.edu.unasp.listaviva.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Categoria dentro de UMA lista (RF17–RF19).
 *
 * O índice único (listId, nameNormalized) é quem garante a RN06 no
 * próprio banco. [nameNormalized] existe porque a regra pede unicidade
 * "sem diferenciar maiúsculas": comparamos essa coluna, não [name].
 */
@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = ItemListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("listId"),
        Index(value = ["listId", "nameNormalized"], unique = true)
    ]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listId: Long,
    val name: String,
    val nameNormalized: String,
    val colorIndex: Int,
    val sortOrder: Int = 0,
    val createdAt: Long
)
