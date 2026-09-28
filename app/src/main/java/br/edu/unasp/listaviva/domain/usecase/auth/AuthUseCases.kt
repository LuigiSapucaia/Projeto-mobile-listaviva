package br.edu.unasp.listaviva.domain.usecase.auth

import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.repository.AuthRepository
import br.edu.unasp.listaviva.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * RN13: e-mail com formato básico e senha com no mínimo 6 caracteres.
 * RN15: nome de exibição entre 1 e 40 caracteres.
 */
class RegisterWithEmailUseCase(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(name: String, email: String, password: String): AppResult<Unit> {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || trimmedName.length > 40) {
            return AppResult.Failure(AppError.Validation("name", "invalid_length"))
        }
        if (!email.contains("@") || !email.substringAfter("@").contains(".")) {
            return AppResult.Failure(AppError.Validation("email", "invalid_format"))
        }
        if (password.length < 6) {
            return AppResult.Failure(AppError.Validation("password", "too_short"))
        }

        return when (val result = authRepository.registerWithEmail(trimmedName, email, password)) {
            is AppResult.Failure -> result
            is AppResult.Success -> {
                val session = result.data
                profileRepository.ensureProfile(session.uid, trimmedName, email, photoUrl = null)
            }
        }
    }
}

class SignInWithEmailUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AppResult<Unit> {
        if (email.isBlank() || password.isBlank()) {
            return AppResult.Failure(AppError.Validation("form", "empty_fields"))
        }
        return when (val result = authRepository.signInWithEmail(email, password)) {
            is AppResult.Failure -> result
            is AppResult.Success -> AppResult.Success(Unit)
        }
    }
}

/** Login e cadastro por Google são a MESMA operação no Firebase — por isso também chama ensureProfile. */
class SignInWithGoogleUseCase(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(idToken: String): AppResult<Unit> =
        when (val result = authRepository.signInWithGoogle(idToken)) {
            is AppResult.Failure -> result
            is AppResult.Success -> {
                val session = result.data
                profileRepository.ensureProfile(
                    uid = session.uid,
                    displayName = session.displayName ?: "Usuário",
                    email = session.email ?: "",
                    photoUrl = session.photoUrl
                )
            }
        }
}

class SignOutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke() = authRepository.signOut()
}

/** Reduz a sessão inteira a só o que a maioria das telas precisa: o uid (adicionado na Fase 12). */
class ObserveCurrentUidUseCase(authRepository: AuthRepository) {
    val uid: Flow<String?> = authRepository.session.map { it?.uid }
}
