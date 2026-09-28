package br.edu.unasp.listaviva.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.listtype.ListTypeConfig
import br.edu.unasp.listaviva.domain.listtype.ListTypeRegistry
import br.edu.unasp.listaviva.domain.repository.ProfileRepository
import br.edu.unasp.listaviva.domain.usecase.auth.ObserveCurrentUidUseCase
import br.edu.unasp.listaviva.domain.usecase.profile.SaveInterestTypesUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val availableTypes: List<ListTypeConfig> = ListTypeRegistry.all(),
    val selectedIds: Set<String> = emptySet(),
    val isSaving: Boolean = false,
    val error: AppError? = null
)

sealed interface OnboardingEvent {
    data object Finished : OnboardingEvent
}

class OnboardingViewModel(
    private val observeCurrentUid: ObserveCurrentUidUseCase,
    private val saveInterestTypes: SaveInterestTypesUseCase,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<OnboardingEvent>()
    val events = _events.receiveAsFlow()

    fun onToggleType(typeId: String) {
        _uiState.update { state ->
            val newSelection = if (typeId in state.selectedIds) state.selectedIds - typeId else state.selectedIds + typeId
            state.copy(selectedIds = newSelection)
        }
    }

    fun onContinueOrSkip() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val uid = observeCurrentUid.uid.filterNotNull().first()

            when (val result = saveInterestTypes(uid, _uiState.value.selectedIds.toList())) {
                is AppResult.Success -> {
                    profileRepository.markOnboardingDone(uid)
                    _events.send(OnboardingEvent.Finished)
                }
                is AppResult.Failure -> _uiState.update { it.copy(isSaving = false, error = result.error) }
            }
        }
    }
}
