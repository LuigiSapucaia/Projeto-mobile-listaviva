package br.edu.unasp.listaviva.fakes

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.AuthSession
import br.edu.unasp.listaviva.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAuthRepository : AuthRepository {
    override val session = MutableStateFlow<AuthSession?>(null)
    var nextResult: AppResult<AuthSession> = AppResult.Success(AuthSession("uid1", "t@t.com", "Teste", null))

    override suspend fun signInWithEmail(email: String, password: String) = nextResult
    override suspend fun registerWithEmail(name: String, email: String, password: String) = nextResult
    override suspend fun signInWithGoogle(idToken: String) = nextResult
    override suspend fun signOut() { session.value = null }
}
