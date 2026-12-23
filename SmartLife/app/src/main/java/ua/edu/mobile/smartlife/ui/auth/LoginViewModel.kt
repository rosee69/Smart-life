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

data class LoginUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun login(
        username: String,
        password: String,
        rememberMe: Boolean
    ) {
        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)

            try {
                authRepository.login(
                    username = username,
                    password = password,
                    rememberMe = rememberMe
                )
                authRepository.getCurrentUser()

                _uiState.value = LoginUiState(
                    isLoggedIn = true
                )
            } catch (e: Exception) {
                _uiState.value = LoginUiState(
                    errorMessage = "Помилка входу. Перевірте логін і пароль."
                )
            }
        }
    }
}
