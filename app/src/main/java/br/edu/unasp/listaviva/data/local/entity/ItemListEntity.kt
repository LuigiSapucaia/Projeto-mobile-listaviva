package br.edu.unasp.listaviva.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Uma lista criada pelo usuário (Mercado, Farmácia, Cabelo — RF08/RF21).
 *
 * [ownerUid] é a FK que amarra a lista a um dono, com CASCADE. [typeId]
 * segue a mesma lógica da PreferredTypeEntity — string livre, resolvida
 * pelo ListTypeRegistry, nunca uma FK.
 */
@Entity(
    tableName = "lists",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["uid"],
            childColumns = ["ownerUid"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("ownerUid")]
)
data class ItemListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUid: String,
    val name: String,
    val typeId: String,
    val createdAt: Long,
    val updatedAt: Long
)
