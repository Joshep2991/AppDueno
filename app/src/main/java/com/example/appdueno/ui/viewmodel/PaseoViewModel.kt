package com.example.appdueno.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdueno.data.model.Walk
import com.example.appdueno.data.model.WalkPhoto
import com.example.appdueno.data.repository.RepoPaseos
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WalkUiState(
    val isLoading: Boolean = false,
    val walks: List<Walk> = emptyList(),
    val currentWalks: List<Walk> = emptyList(),
    val historyWalks: List<Walk> = emptyList(),
    val selectedWalk: Walk? = null,
    val walkPhotos: List<WalkPhoto> = emptyList(),
    val error: String? = null,
    val success: Boolean = false,
    val isPolling: Boolean = false
)

class WalkViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(WalkUiState())
    val uiState: StateFlow<WalkUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null

    fun loadWalks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoPaseos.getWalks()
            result.fold(
                onSuccess = { walks ->
                    // Log para debug - ver qué estados llegan
                    walks.forEach { walk ->
                        android.util.Log.d("WalkViewModel", "Walk ${walk.id}: status='${walk.status}'")
                    }

                    // Filtrar paseos SOLO por estado
                    // Los estados vienen en inglés desde la API: pending, accepted, in_progress, completed, rejected
                    // Pero también pueden venir en español o con mayúsculas/minúsculas
                    val current = walks.filter { walk ->
                        val status = walk.status.lowercase().trim()
                        status in listOf("pending", "accepted", "in_progress", "pendiente", "aceptado", "en curso")
                    }

                    // Solo los paseos completados van al historial
                    // Aceptamos "completed", "finished" y "finalizado"
                    val history = walks.filter { walk ->
                        val status = walk.status.lowercase().trim()
                        status in listOf("completed", "finished", "finalizado")
                    }

                    android.util.Log.d("WalkViewModel", "Total walks: ${walks.size}, Current: ${current.size}, History: ${history.size}")

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        walks = walks,
                        currentWalks = current,
                        historyWalks = history,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error cargando paseos"
                    )
                }
            )
        }
    }

    fun loadWalkById(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoPaseos.getWalkById(id)
            result.fold(
                onSuccess = { walk ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        selectedWalk = walk,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error cargando paseo"
                    )
                }
            )
        }
    }

    fun createWalk(
        walkerId: Int,
        petId: Int,
        scheduledAt: String,
        durationMinutes: Int,
        userAddressId: Int?,
        notes: String?
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoPaseos.createWalk(
                walkerId, petId, scheduledAt, durationMinutes, userAddressId, notes
            )
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        success = true,
                        error = null
                    )
                    loadWalks()
                },
                onFailure = { exception ->
                    // Proporcionar mensajes de error más amigables
                    val errorMessage = when {
                        exception.message?.contains("datetime", ignoreCase = true) == true ->
                            "Formato de fecha u hora incorrecto. Use YYYY-MM-DD para fecha y HH:mm para hora"
                        exception.message?.contains("address", ignoreCase = true) == true ->
                            "Debe seleccionar una dirección válida"
                        else -> exception.message ?: "Error creando paseo"
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = errorMessage
                    )
                }
            )
        }
    }

    fun loadWalkPhotos(walkId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoPaseos.getWalkPhotos(walkId)
            result.fold(
                onSuccess = { photos ->
                    android.util.Log.d("WalkViewModel", "Loaded ${photos.size} photos for walk $walkId")
                    photos.forEach { photo ->
                        android.util.Log.d("WalkViewModel", "Photo ${photo.id}: photoUrl='${photo.photoUrl}'")
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        walkPhotos = photos,
                        error = null
                    )
                },
                onFailure = { exception ->
                    android.util.Log.e("WalkViewModel", "Error loading photos: ${exception.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error cargando fotos"
                    )
                }
            )
        }
    }

    fun submitReview(walkId: Int, rating: Int, comment: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoPaseos.submitReview(walkId, rating, comment)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        success = true,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error enviando review"
                    )
                }
            )
        }
    }

    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(success = false)
    }


    fun setError(message: String) {
        _uiState.value = _uiState.value.copy(error = message)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Inicia el polling automático del paseo para actualizar el recorrido en tiempo real.
     * Solo debe llamarse cuando el paseo está en estado "accepted" o "in_progress".
     */
    fun startPollingWalk(walkId: Int) {
        android.util.Log.d("WalkViewModel", "Starting polling for walk $walkId")

        // Cancelar cualquier polling previo
        stopPollingWalk()

        _uiState.value = _uiState.value.copy(isPolling = true)

        pollingJob = viewModelScope.launch {
            while (true) {
                try {
                    android.util.Log.d("WalkViewModel", "Polling walk $walkId...")
                    val result = RepoPaseos.getWalkById(walkId)

                    result.fold(
                        onSuccess = { walk ->
                            val previousRouteSize = _uiState.value.selectedWalk?.locations?.size ?: 0
                            val newRouteSize = walk.locations?.size ?: 0

                            if (newRouteSize > previousRouteSize) {
                                android.util.Log.d("WalkViewModel", "Route updated: $previousRouteSize -> $newRouteSize points")
                            }

                            _uiState.value = _uiState.value.copy(
                                selectedWalk = walk,
                                error = null
                            )

                            // Si el paseo ya no está en progreso, detener el polling
                            val status = walk.status.lowercase().trim()
                            if (status !in listOf("accepted", "in_progress", "aceptado", "en curso")) {
                                android.util.Log.d("WalkViewModel", "Walk status changed to '$status', stopping polling")
                                stopPollingWalk()
                                return@launch
                            }
                        },
                        onFailure = { exception ->
                            android.util.Log.e("WalkViewModel", "Error polling walk: ${exception.message}")
                            // No actualizar el error en UI para no interrumpir la experiencia
                            // Solo loguear el error
                        }
                    )
                } catch (e: Exception) {
                    android.util.Log.e("WalkViewModel", "Exception during polling: ${e.message}")
                }

                // Esperar 60 segundos antes de la siguiente actualización
                delay(60_000)
            }
        }
    }

    /**
     * Detiene el polling automático del paseo.
     */
    fun stopPollingWalk() {
        android.util.Log.d("WalkViewModel", "Stopping polling")
        pollingJob?.cancel()
        pollingJob = null
        _uiState.value = _uiState.value.copy(isPolling = false)
    }

    override fun onCleared() {
        super.onCleared()
        stopPollingWalk()
    }
}

