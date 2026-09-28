package br.edu.unasp.listaviva.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.listaviva.domain.repository.AuthRepository
import br.edu.unasp.listaviva.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

sealed interface SplashDestination {
    data object Loading : SplashDestination
    data object Login : SplashDestination
    data object Onboarding : SplashDestination
    data object Lists : SplashDestination
}

/** RF04: decide a rota inicial olhando a sessão (Firebase) e, se logado, o onboardingDone do perfil local (Room). */
class SplashViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    val destination = MutableStateFlow<SplashDestination>(SplashDestination.Loading)

    init {
        viewModelScope.launch {
            authRepository.session.collect { session ->
                if (session == null) {
                    destination.value = SplashDestination.Login
                } else {
                    profileRepository.observeProfile(session.uid).collect { user ->
                        destination.value = when {
                            user == null -> SplashDestination.Login
                            !user.onboardingDone -> SplashDestination.Onboarding
                            else -> SplashDestination.Lists
                        }
                    }
                }
            }
        }
    }
}
