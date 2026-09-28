package br.edu.unasp.listaviva.domain.usecase.profile

import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.domain.model.User
import br.edu.unasp.listaviva.domain.repository.ProfileRepository

/** RF05: guarda os tipos que o usuário marcou no onboarding. */
class SaveInterestTypesUseCase(private val profileRepository: ProfileRepository) {
    suspend operator fun invoke(uid: String, typeIds: List<String>): AppResult<Unit> {
        val validIds = typeIds.filter { id -> ListTypeRegistry.all().any { it.id == id } }
        return profileRepository.savePreferredTypes(uid, validIds)
    }
}

/** RN15 aplicada de novo aqui: mesma regra protegida em dois pontos de entrada (cadastro e edição). */
class UpdateProfileUseCase(private val profileRepository: ProfileRepository) {
    suspend operator fun invoke(user: User): AppResult<Unit> {
        val trimmed = user.displayName.trim()
        if (trimmed.isEmpty() || trimmed.length > 40) {
            return AppResult.Failure(AppError.Validation("displayName", "invalid_length"))
        }
        return profileRepository.updateProfile(user.copy(displayName = trimmed))
    }
}
