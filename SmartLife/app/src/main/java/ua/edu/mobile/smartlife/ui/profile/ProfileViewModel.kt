package ua.edu.mobile.smartlife.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ua.edu.mobile.smartlife.data.auth.AuthRepository
import ua.edu.mobile.smartlife.data.remote.AuthUserDto

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: AuthUserDto? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadUser() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState(isLoading = true)

            try {
                val user = authRepository.getCurrentUser()

                _uiState.value = ProfileUiState(
                    user = user
                )
            } catch (e: Exception) {
                _uiState.value = ProfileUiState(
                    errorMessage = "Не вдалося завантажити дані профілю."
                )
            }
        }
    }
}