package br.edu.unasp.listaviva.fakes

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.User
import br.edu.unasp.listaviva.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeProfileRepository : ProfileRepository {
    private val profiles = MutableStateFlow<Map<String, User>>(emptyMap())
    private val preferredTypes = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    var lastUpdated: User? = null

    // Simplificação: devolve um snapshot num novo MutableStateFlow a cada chamada.
    // Suficiente para os testes deste projeto (ver Fase 16, "possíveis problemas").
    override fun observeProfile(uid: String) = MutableStateFlow(profiles.value[uid])

    override suspend fun ensureProfile(uid: String, displayName: String, email: String, photoUrl: String?): AppResult<Unit> {
        if (profiles.value[uid] == null) {
            profiles.value = profiles.value + (uid to User(uid, displayName, email, photoUrl, "#000", false))
        }
        return AppResult.Success(Unit)
    }

    override suspend fun updateProfile(user: User): AppResult<Unit> {
        lastUpdated = user
        profiles.value = profiles.value + (user.uid to user)
        return AppResult.Success(Unit)
    }

    override fun observePreferredTypes(uid: String) = MutableStateFlow(preferredTypes.value[uid].orEmpty())

    override suspend fun savePreferredTypes(uid: String, typeIds: List<String>): AppResult<Unit> {
        preferredTypes.value = preferredTypes.value + (uid to typeIds)
        return AppResult.Success(Unit)
    }

    override suspend fun markOnboardingDone(uid: String): AppResult<Unit> {
        profiles.value[uid]?.let { profiles.value = profiles.value + (uid to it.copy(onboardingDone = true)) }
        return AppResult.Success(Unit)
    }
}
