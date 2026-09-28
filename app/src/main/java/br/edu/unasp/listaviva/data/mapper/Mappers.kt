package br.edu.unasp.listaviva.data.mapper

import br.edu.unasp.listaviva.data.local.entity.CategoryEntity
import br.edu.unasp.listaviva.data.local.entity.ItemEntity
import br.edu.unasp.listaviva.data.local.entity.ItemListEntity
import br.edu.unasp.listaviva.data.local.entity.UserEntity
import br.edu.unasp.listaviva.data.remote.dto.ProductHitDto
import br.edu.unasp.listaviva.domain.model.Category
import br.edu.unasp.listaviva.domain.model.Item
import br.edu.unasp.listaviva.domain.model.ItemList
import br.edu.unasp.listaviva.domain.model.ProductSuggestion
import br.edu.unasp.listaviva.domain.model.User

// ---------------- User ----------------
fun UserEntity.toDomain() = User(uid, displayName, email, photoUrl, avatarColorHex, onboardingDone)
fun User.toEntity(createdAt: Long) =
    UserEntity(uid, displayName, email, photoUrl, avatarColorHex, onboardingDone, createdAt)

// ---------------- ItemList ----------------
fun ItemListEntity.toDomain() = ItemList(id, ownerUid, name, typeId, createdAt, updatedAt)
fun ItemList.toEntity() = ItemListEntity(id, ownerUid, name, typeId, createdAt, updatedAt)

// ---------------- Category ----------------
fun CategoryEntity.toDomain() = Category(id, listId, name, colorIndex, sortOrder)
fun Category.toEntity(nameNormalized: String, createdAt: Long) =
    CategoryEntity(id, listId, name, nameNormalized, colorIndex, sortOrder, createdAt)

// ---------------- Item ----------------
fun ItemEntity.toDomain() = Item(id, listId, categoryId, name, quantity, isDone, extras, sortOrder, createdAt)
fun Item.toEntity() = ItemEntity(id, listId, categoryId, name, quantity, isDone, extras, sortOrder, createdAt)

// ---------------- Product (Mercado) ----------------
/** Regra do contrato (Fase 6): hits sem nome não viram sugestão. */
fun ProductHitDto.toDomainOrNull(): ProductSuggestion? {
    val name = productName?.trim().orEmpty()
    if (name.isEmpty()) return null
    return ProductSuggestion(
        name = name,
        brand = brands.firstOrNull(),
        barcode = code
    )
}

fun List<ProductHitDto>.toProductSuggestions(): List<ProductSuggestion> =
    mapNotNull { it.toDomainOrNull() }
