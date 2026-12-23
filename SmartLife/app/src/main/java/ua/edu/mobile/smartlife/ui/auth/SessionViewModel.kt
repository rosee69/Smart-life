package ua.edu.mobile.smartlife.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ua.edu.mobile.smartlife.data.auth.AuthRepository

data class SessionUiState(
    val isChecking: Boolean = true,
    val isLoggedIn: Boolean = false
)

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionUiState())
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    init {
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            try {
                val session = authRepository.restoreSession()

                _uiState.value = SessionUiState(
                    isChecking = false,
                    isLoggedIn = session != null
                )
            } catch (e: Exception) {
                _uiState.value = SessionUiState(
                    isChecking = false,
                    isLoggedIn = false
                )
            }
        }
    }

    fun refreshSessionState() {
        restoreSession()
    }
    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = SessionUiState(
                isChecking = false,
                isLoggedIn = false
            )
            onLoggedOut()
        }
    }
}