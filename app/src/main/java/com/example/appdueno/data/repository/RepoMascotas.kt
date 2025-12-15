package com.example.appdueno.data.repository

import android.util.Log
import com.example.appdueno.data.api.RetrofitClient
import com.example.appdueno.data.model.Pet
import com.example.appdueno.data.model.PetRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody

object RepoMascotas {

    private const val IMAGE_BASE = "https://apimascotas.jmacboy.com"
    private const val TAG = "PetRepository"

    private fun cleanRaw(raw: String?): String? {
        if (raw == null) return null
        var s = raw.trim()
        // eliminar comillas alrededor si existen
        if ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'"))) {
            s = s.substring(1, s.length - 1)
        }
        // des-escape de backslashes
        s = s.replace("\\/", "/")
        // tratar la cadena literal "null" como nula
        if (s.equals("null", ignoreCase = true)) return null
        return s
    }

    private fun toAbsoluteUrl(raw: String?): String? {
        val cleaned = cleanRaw(raw) ?: return null
        if (cleaned.isBlank()) return null
        return if (cleaned.startsWith("http", ignoreCase = true)) cleaned else if (cleaned.startsWith("/")) IMAGE_BASE + cleaned else IMAGE_BASE + "/" + cleaned
    }

    private fun normalizePet(pet: Pet): Pet {
        val normalized = toAbsoluteUrl(pet.photoUrl)
        Log.i(TAG, "Pet id=${pet.id} raw=")
        Log.i(TAG, "    rawValue='${pet.photoUrl}' normalized='${normalized}'")
        return pet.copy(photoUrl = normalized)
    }

    suspend fun getPets(): Result<List<Pet>> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.getPets()
            if (response.isSuccessful && response.body() != null) {
                val list = response.body()!!.map { normalizePet(it) }
                Result.success(list)
            } else {
                Result.failure(Exception("Error obteniendo mascotas: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPet(name: String, type: String, notes: String?): Result<Pet> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.createPet(PetRequest(name, type, notes))
            if (response.isSuccessful && response.body() != null) {
                Result.success(normalizePet(response.body()!!))
            } else {
                Result.failure(Exception("Error creando mascota: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePet(id: Int, name: String, type: String, notes: String?): Result<Pet> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.updatePet(id, PetRequest(name, type, notes))
            if (response.isSuccessful && response.body() != null) {
                Result.success(normalizePet(response.body()!!))
            } else {
                Result.failure(Exception("Error actualizando mascota: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePet(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.deletePet(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error eliminando mascota: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadPetPhoto(id: Int, photo: MultipartBody.Part): Result<Pet> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.uploadPetPhoto(id, photo)
            Log.i(TAG, "uploadPetPhoto response: code=${response.code()} message=${response.message()}")
            if (response.isSuccessful && response.body() != null) {
                val pet = normalizePet(response.body()!!)
                Log.i(TAG, "uploadPetPhoto success for petId=${pet.id} photoUrl=${pet.photoUrl}")
                Result.success(pet)
            } else {
                val err = response.errorBody()?.string()
                Log.e(TAG, "uploadPetPhoto failed code=${response.code()} body=$err")
                Result.failure(Exception("Error subiendo foto: ${response.message()} - $err"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "uploadPetPhoto exception", e)
            Result.failure(e)
        }
    }
}
