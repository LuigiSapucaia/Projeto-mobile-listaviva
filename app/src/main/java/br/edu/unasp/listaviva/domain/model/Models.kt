package br.edu.unasp.listaviva.domain.model

data class User(
    val uid: String,
    val displayName: String,
    val email: String,
    val photoUrl: String?,
    val avatarColorHex: String,
    val onboardingDone: Boolean
)

/** O que sobra da sessão do Firebase depois de traduzida — o domain nunca vê um FirebaseUser. */
data class AuthSession(
    val uid: String,
    val email: String?,
    val displayName: String?,
    val photoUrl: String?
)

data class ItemList(
    val id: Long,
    val ownerUid: String,
    val name: String,
    val typeId: String,
    val createdAt: Long,
    val updatedAt: Long
)

data class Category(
    val id: Long,
    val listId: Long,
    val name: String,
    val colorIndex: Int,
    val sortOrder: Int
)

data class Item(
    val id: Long,
    val listId: Long,
    val categoryId: Long?,
    val name: String,
    val quantity: Int,
    val isDone: Boolean,
    val extras: Map<String, String>,
    val sortOrder: Int,
    val createdAt: Long
)

data class ProductSuggestion(
    val name: String,
    val brand: String?,
    val barcode: String?
)
