package br.edu.unasp.listaviva.data.auth

import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.AuthSession
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Única classe do projeto que importa com.google.firebase.auth.
 * Traduz FirebaseUser -> AuthSession e qualquer exceção do Firebase em
 * AppError.Auth com um MOTIVO estável (não o texto da exceção, que muda
 * de idioma/versão) — a tela (Fase 14) decide a frase em pt-BR.
 */
class FirebaseAuthDataSource(private val firebaseAuth: FirebaseAuth) {

    val session: Flow<AuthSession?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser?.let {
                AuthSession(it.uid, it.email, it.displayName, it.photoUrl?.toString())
            })
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    suspend fun signInWithEmail(email: String, password: String): AppResult<AuthSession> =
        runAuthCall { firebaseAuth.signInWithEmailAndPassword(email, password).await() }

    suspend fun registerWithEmail(name: String, email: String, password: String): AppResult<AuthSession> =
        runAuthCall {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            result.user?.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(name).build()
            )?.await()
            result
        }

    suspend fun signInWithGoogle(idToken: String): AppResult<AuthSession> =
        runAuthCall {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            firebaseAuth.signInWithCredential(credential).await()
        }

    suspend fun signOut() = firebaseAuth.signOut()

    private inline fun runAuthCall(block: () -> AuthResult): AppResult<AuthSession> = try {
        val user = block().user
        if (user == null) {
            AppResult.Failure(AppError.Auth("unknown"))
        } else {
            AppResult.Success(AuthSession(user.uid, user.email, user.displayName, user.photoUrl?.toString()))
        }
    } catch (e: CancellationException) {
        throw e // Fase 15: nunca converter cancelamento em erro de autenticação.
    } catch (e: Exception) {
        AppResult.Failure(AppError.Auth(e.toAuthReason()))
    }
}

/**
 * Mapeia pelo TIPO da exceção, nunca pela mensagem — testável e estável
 * entre versões/idiomas do SDK do Firebase.
 */
fun Exception.toAuthReason(): String = when (this) {
    is FirebaseAuthWeakPasswordException -> "weak_password"            // subclasse: PRIMEIRO
    is FirebaseAuthInvalidCredentialsException -> "invalid_credentials" // superclasse: depois
    is FirebaseAuthUserCollisionException -> "email_already_in_use"
    is FirebaseAuthInvalidUserException -> "user_not_found"
    else -> "unknown"
}
