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

data class RegisterUiState(
    val isLoading: Boolean = false,
    val isRegistered: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun validate(
        username: String,
        password: String,
        email: String,
        firstName: String,
        lastName: String
    ): String? {
        return RegisterValidator.validate(
            username = username,
            password = password,
            email = email,
            firstName = firstName,
            lastName = lastName
        )
    }
    fun register(
        username: String,
        password: String,
        email: String,
        firstName: String,
        lastName: String
    ) {
        viewModelScope.launch {
            val validationError = validate(
                username = username,
                password = password,
                email = email,
                firstName = firstName,
                lastName = lastName
            )

            if (validationError != null) {
                _uiState.value = RegisterUiState(
                    errorMessage = validationError
                )
                return@launch
            }

            _uiState.value = RegisterUiState(isLoading = true)

            try {
                authRepository.register(
                    username = username,
                    password = password,
                    email = email,
                    firstName = firstName,
                    lastName = lastName
                )

                _uiState.value = RegisterUiState(isRegistered = true)
            } catch (e: Exception) {
                _uiState.value = RegisterUiState(
                    errorMessage = e.message
                        ?: "Не вдалося зареєструвати користувача."
                )
            }
        }
    }
}