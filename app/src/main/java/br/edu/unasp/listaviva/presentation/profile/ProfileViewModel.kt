package br.edu.unasp.listaviva.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.User
import br.edu.unasp.listaviva.domain.repository.ProfileRepository
import br.edu.unasp.listaviva.domain.usecase.auth.ObserveCurrentUidUseCase
import br.edu.unasp.listaviva.domain.usecase.auth.SignOutUseCase
import br.edu.unasp.listaviva.domain.usecase.profile.UpdateProfileUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Content(val user: User) : ProfileUiState
    data class Error(val error: AppError) : ProfileUiState
}

sealed interface ProfileEvent {
    data object SignedOut : ProfileEvent
    data class ShowError(val error: AppError) : ProfileEvent
}

/** RF06/RF07. Segue o mesmo padrão de todos os outros ViewModels (Fase 12), completado na Fase 20. */
class ProfileViewModel(
    private val observeCurrentUid: ObserveCurrentUidUseCase,
    private val profileRepository: ProfileRepository,
    private val updateProfile: UpdateProfileUseCase,
    private val signOut: SignOutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<ProfileEvent>()
    val events = _events.receiveAsFlow()

    init {
        observeCurrentUid.uid
            .filterNotNull()
            .flatMapLatest { uid -> profileRepository.observeProfile(uid) }
            .onEach { user ->
                _uiState.value = if (user != null) ProfileUiState.Content(user) else ProfileUiState.Loading
            }
            .launchIn(viewModelScope)
    }

    fun onSaveName(newName: String) {
        val current = (_uiState.value as? ProfileUiState.Content)?.user ?: return
        viewModelScope.launch {
            val result = updateProfile(current.copy(displayName = newName))
            if (result is AppResult.Failure) _events.send(ProfileEvent.ShowError(result.error))
        }
    }

    /** RF06 ampliada: a pessoa escolhe uma foto da galeria (Photo Picker) pra personalizar o perfil.
     *  [localPath] já é o caminho do arquivo copiado para o armazenamento do app — ver ProfileEditScreen. */
    fun onPhotoSelected(localPath: String) {
        val current = (_uiState.value as? ProfileUiState.Content)?.user ?: return
        viewModelScope.launch {
            val result = updateProfile(current.copy(photoUrl = localPath))
            if (result is AppResult.Failure) _events.send(ProfileEvent.ShowError(result.error))
        }
    }

    fun onSignOut() {
        viewModelScope.launch {
            signOut()
            _events.send(ProfileEvent.SignedOut)
        }
    }
}
