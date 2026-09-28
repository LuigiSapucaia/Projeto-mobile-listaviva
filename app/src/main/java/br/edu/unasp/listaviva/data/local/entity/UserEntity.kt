package br.edu.unasp.listaviva.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa o perfil local do usuário autenticado.
 *
 * O [uid] é o MESMO id que o Firebase Auth gera para a conta — não geramos
 * outro id aqui. Isso evita ter "duas identidades" para a mesma pessoa
 * (uma no Firebase, outra no Room) e é a base do isolamento de dados: toda
 * lista pertence a um [uid] (RN01).
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String?,
    val avatarColorHex: String = "#2E5232",
    val onboardingDone: Boolean = false,
    val createdAt: Long
)
