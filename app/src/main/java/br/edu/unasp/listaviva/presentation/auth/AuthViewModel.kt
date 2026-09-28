package br.edu.unasp.listaviva.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.usecase.auth.RegisterWithEmailUseCase
import br.edu.unasp.listaviva.domain.usecase.auth.SignInWithEmailUseCase
import br.edu.unasp.listaviva.domain.usecase.auth.SignInWithGoogleUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Error(val error: AppError) : AuthUiState
}

/** Evento único: a tela navega para Onboarding/Lists só UMA vez, nunca de novo numa recomposição. */
sealed interface AuthEvent {
    data object AuthenticatedSuccessfully : AuthEvent
}

class AuthViewModel(
    private val signInWithEmail: SignInWithEmailUseCase,
    private val registerWithEmail: RegisterWithEmailUseCase,
    private val signInWithGoogle: SignInWithGoogleUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<AuthEvent>()
    val events = _events.receiveAsFlow()

    fun onSignIn(email: String, password: String) = runAuthAction {
        signInWithEmail(email, password)
    }

    fun onRegister(name: String, email: String, password: String) = runAuthAction {
        registerWithEmail(name, email, password)
    }

    fun onGoogleIdTokenReceived(idToken: String) = runAuthAction {
        signInWithGoogle(idToken)
    }

    private fun runAuthAction(action: suspend () -> AppResult<Unit>) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            when (val result = action()) {
                is AppResult.Success -> {
                    _uiState.value = AuthUiState.Idle
                    _events.send(AuthEvent.AuthenticatedSuccessfully)
                }
                is AppResult.Failure -> _uiState.value = AuthUiState.Error(result.error)
            }
        }
    }
}
