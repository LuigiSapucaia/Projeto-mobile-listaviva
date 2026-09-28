package br.edu.unasp.listaviva.domain.repository

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.AuthSession
import br.edu.unasp.listaviva.domain.model.Category
import br.edu.unasp.listaviva.domain.model.Item
import br.edu.unasp.listaviva.domain.model.ItemList
import br.edu.unasp.listaviva.domain.model.ProductSuggestion
import br.edu.unasp.listaviva.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** null = ninguém autenticado. É o que o Splash (S01) observa para decidir a rota. */
    val session: Flow<AuthSession?>

    suspend fun signInWithEmail(email: String, password: String): AppResult<AuthSession>
    suspend fun registerWithEmail(name: String, email: String, password: String): AppResult<AuthSession>
    suspend fun signInWithGoogle(idToken: String): AppResult<AuthSession>
    suspend fun signOut()
}

interface ProfileRepository {
    fun observeProfile(uid: String): Flow<User?>

    /** Cria a linha local se ainda não existir (1º login) — RN01. */
    suspend fun ensureProfile(uid: String, displayName: String, email: String, photoUrl: String?): AppResult<Unit>

    suspend fun updateProfile(user: User): AppResult<Unit>
    fun observePreferredTypes(uid: String): Flow<List<String>>
    suspend fun savePreferredTypes(uid: String, typeIds: List<String>): AppResult<Unit>
    suspend fun markOnboardingDone(uid: String): AppResult<Unit>
}

interface ListRepository {
    fun observeAllForUser(ownerUid: String): Flow<List<ItemList>>
    fun observeById(id: Long): Flow<ItemList?>

    /** Só insere a lista. Categorias padrão (RN07) são criadas pela UseCase (Fase 11). */
    suspend fun create(ownerUid: String, name: String, typeId: String): AppResult<Long>
    suspend fun rename(list: ItemList, newName: String): AppResult<Unit>
    suspend fun delete(list: ItemList): AppResult<Unit>
}

interface CategoryRepository {
    fun observeForList(listId: Long): Flow<List<Category>>
    suspend fun create(listId: Long, name: String, colorIndex: Int, sortOrder: Int): AppResult<Long>
    suspend fun update(category: Category): AppResult<Unit>
    suspend fun delete(category: Category): AppResult<Unit>
    /** Usado pela UI (Fase 14) para montar "N itens ficarão sem categoria" antes de confirmar (RN08). */
    suspend fun countItemsInCategory(categoryId: Long): Int
}

interface ItemRepository {
    fun observeForList(listId: Long): Flow<List<Item>>
    suspend fun add(item: Item): AppResult<Long>
    suspend fun update(item: Item): AppResult<Unit>
    suspend fun delete(item: Item): AppResult<Unit>
    suspend fun setDone(id: Long, isDone: Boolean): AppResult<Unit>
}

interface ProductSearchRepository {
    suspend fun search(query: String): AppResult<List<ProductSuggestion>>
}
