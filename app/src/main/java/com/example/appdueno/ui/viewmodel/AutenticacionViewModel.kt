package com.example.appdueno.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdueno.data.model.User
import com.example.appdueno.data.repository.RepoAutenticacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val user: User? = null,
    val error: String? = null
)

class AuthViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoAutenticacion.login(email, password)
            result.fold(
                onSuccess = { loginResponse ->
                    // Token ya guardado en el repository, ahora obtener el usuario desde /me
                    val userResult = RepoAutenticacion.getCurrentUser()
                    userResult.fold(
                        onSuccess = { user ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                user = user,
                                error = null
                            )
                        },
                        onFailure = { exception ->
                            // Si falla obtener el usuario, igual marcamos como logueado
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                user = loginResponse.user,
                                error = null
                            )
                        }
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error en el login"
                    )
                }
            )
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoAutenticacion.register(name, email, password)
            result.fold(
                onSuccess = { loginResponse ->
                    // Token ya guardado en el repository, ahora obtener el usuario desde /me
                    val userResult = RepoAutenticacion.getCurrentUser()
                    userResult.fold(
                        onSuccess = { user ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                user = user,
                                error = null
                            )
                        },
                        onFailure = { exception ->
                            // Si falla obtener el usuario, igual marcamos como logueado
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                user = loginResponse.user,
                                error = null
                            )
                        }
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error en el registro"
                    )
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            RepoAutenticacion.logout()
            _uiState.value = AuthUiState()
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun checkAuthStatus() {
        viewModelScope.launch {
            val result = RepoAutenticacion.getCurrentUser()
            result.fold(
                onSuccess = { user ->
                    _uiState.value = _uiState.value.copy(
                        isLoggedIn = true,
                        user = user
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoggedIn = false)
                }
            )
        }
    }

    fun uploadOwnerPhoto(photo: okhttp3.MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoAutenticacion.uploadOwnerPhoto(photo)
            result.fold(
                onSuccess = { updatedUser ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        user = updatedUser,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error subiendo foto"
                    )
                }
            )
        }
    }
}

