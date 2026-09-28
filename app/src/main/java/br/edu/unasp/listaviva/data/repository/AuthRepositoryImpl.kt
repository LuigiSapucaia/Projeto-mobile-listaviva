package br.edu.unasp.listaviva.data.repository

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.data.auth.FirebaseAuthDataSource
import br.edu.unasp.listaviva.domain.model.AuthSession
import br.edu.unasp.listaviva.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class AuthRepositoryImpl(
    private val dataSource: FirebaseAuthDataSource
) : AuthRepository {

    override val session: Flow<AuthSession?> = dataSource.session

    override suspend fun signInWithEmail(email: String, password: String): AppResult<AuthSession> =
        dataSource.signInWithEmail(email, password)

    override suspend fun registerWithEmail(name: String, email: String, password: String): AppResult<AuthSession> =
        dataSource.registerWithEmail(name, email, password)

    override suspend fun signInWithGoogle(idToken: String): AppResult<AuthSession> =
        dataSource.signInWithGoogle(idToken)

    override suspend fun signOut() = dataSource.signOut()
}
