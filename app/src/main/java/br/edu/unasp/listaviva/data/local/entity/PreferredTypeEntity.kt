package br.edu.unasp.listaviva.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Tipos de lista que o usuário marcou como interesse no onboarding (RF05).
 *
 * Chave primária COMPOSTA (uid + typeId). O typeId NÃO é chave estrangeira
 * porque os tipos vivem no código (ListTypeRegistry, Fase 2/11), não numa
 * tabela — assim, criar um tipo novo não exige nenhuma migração de banco (RNF10).
 */
@Entity(
    tableName = "user_preferred_types",
    primaryKeys = ["uid", "typeId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["uid"],
            childColumns = ["uid"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("uid")]
)
data class PreferredTypeEntity(
    val uid: String,
    val typeId: String
)
