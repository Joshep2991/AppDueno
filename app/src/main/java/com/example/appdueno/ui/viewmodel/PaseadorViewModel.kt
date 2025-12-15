package com.example.appdueno.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdueno.data.model.Walker
import com.example.appdueno.data.repository.RepoPaseadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WalkerUiState(
    val isLoading: Boolean = false,
    val walkers: List<Walker> = emptyList(),
    val selectedWalker: Walker? = null,
    val error: String? = null
)

class WalkerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(WalkerUiState())
    val uiState: StateFlow<WalkerUiState> = _uiState.asStateFlow()

    fun loadNearbyWalkers(latitude: String, longitude: String) {
        viewModelScope.launch {
            android.util.Log.d("WalkerViewModel", "Loading nearby walkers: lat=$latitude, lng=$longitude")
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoPaseadores.getNearbyWalkers(latitude, longitude)
            result.fold(
                onSuccess = { walkers ->
                    android.util.Log.d("WalkerViewModel", "Found ${walkers.size} walkers nearby")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        walkers = walkers,
                        error = null
                    )
                },
                onFailure = { exception ->
                    android.util.Log.e("WalkerViewModel", "Error loading walkers: ${exception.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error cargando paseadores"
                    )
                }
            )
        }
    }

    fun loadWalkerById(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoPaseadores.getWalkerById(id)
            result.fold(
                onSuccess = { walker ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedWalker = walker,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error cargando paseador"
                    )
                }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

