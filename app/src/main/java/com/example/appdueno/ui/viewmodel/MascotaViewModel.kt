package com.example.appdueno.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appdueno.data.model.Pet
import com.example.appdueno.data.repository.RepoMascotas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class PetUiState(
    val isLoading: Boolean = false,
    val pets: List<Pet> = emptyList(),
    val selectedPet: Pet? = null,
    val error: String? = null,
    val success: Boolean = false
)

class PetViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PetUiState())
    val uiState: StateFlow<PetUiState> = _uiState.asStateFlow()

    companion object { private const val TAG = "PetViewModel" }

    fun loadPets() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoMascotas.getPets()
            result.fold(
                onSuccess = { pets ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        pets = pets,
                        error = null
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error cargando mascotas"
                    )
                }
            )
        }
    }

    fun createPet(name: String, type: String, notes: String?, photoPart: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoMascotas.createPet(name, type, notes)
            result.fold(
                onSuccess = { pet ->
                    // si hay foto, subirla
                    if (photoPart != null) {
                        val uploadResult = RepoMascotas.uploadPetPhoto(pet.id, photoPart)
                        uploadResult.fold(onSuccess = {
                            Log.i(TAG, "Upload photo success for petId=${pet.id}")
                        }, onFailure = { ex ->
                            Log.e(TAG, "Upload photo failed", ex)
                            _uiState.value = _uiState.value.copy(isLoading = false, error = ex.message ?: "Error subiendo foto")
                            return@launch
                        })
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        success = true,
                        error = null
                    )
                    loadPets()
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error creando mascota"
                    )
                }
            )
        }
    }

    fun updatePet(id: Int, name: String, type: String, notes: String?, photoPart: MultipartBody.Part? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoMascotas.updatePet(id, name, type, notes)
            result.fold(
                onSuccess = { pet ->
                    if (photoPart != null) {
                        val uploadResult = RepoMascotas.uploadPetPhoto(pet.id, photoPart)
                        uploadResult.fold(onSuccess = {
                            Log.i(TAG, "Upload photo success for petId=${pet.id}")
                        }, onFailure = { ex ->
                            Log.e(TAG, "Upload photo failed", ex)
                            _uiState.value = _uiState.value.copy(isLoading = false, error = ex.message ?: "Error subiendo foto")
                            return@launch
                        })
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        success = true,
                        error = null
                    )
                    loadPets()
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error actualizando mascota"
                    )
                }
            )
        }
    }

    fun deletePet(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = RepoMascotas.deletePet(id)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                    loadPets()
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error eliminando mascota"
                    )
                }
            )
        }
    }

    fun selectPet(pet: Pet) {
        _uiState.value = _uiState.value.copy(selectedPet = pet)
    }

    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(success = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
