package com.example.appdueno.data.repository

import com.example.appdueno.data.api.RetrofitClient
import com.example.appdueno.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RepoPaseos {

    suspend fun getWalks(): Result<List<Walk>> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.getWalks()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error obteniendo paseos: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWalkById(id: Int): Result<Walk> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.getWalkById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error obteniendo paseo: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createWalk(
        walkerId: Int,
        petId: Int,
        scheduledAt: String,
        durationMinutes: Int,
        userAddressId: Int?,
        notes: String?
    ): Result<Walk> = withContext(Dispatchers.IO) {
        try {
            val request = WalkRequest(walkerId, petId, scheduledAt, durationMinutes, userAddressId, notes)
            val response = RetrofitClient.apiService.createWalk(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                // Intentar leer el cuerpo del error
                val errorBody = response.errorBody()?.string()
                val errorMessage = if (errorBody != null) {
                    "Error creando paseo (${response.code()}): $errorBody"
                } else {
                    "Error creando paseo: ${response.message()}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error de red: ${e.message}"))
        }
    }

    suspend fun getWalkPhotos(id: Int): Result<List<WalkPhoto>> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("WalkRepository", "Fetching photos for walk $id")
            val response = RetrofitClient.apiService.getWalkPhotos(id)
            android.util.Log.d("WalkRepository", "Response code: ${response.code()}, isSuccessful: ${response.isSuccessful}")

            if (response.isSuccessful && response.body() != null) {
                val photos = response.body()!!
                android.util.Log.d("WalkRepository", "Received ${photos.size} photos")
                photos.forEach { photo ->
                    android.util.Log.d("WalkRepository", "Photo ${photo.id}: walkId=${photo.walkId}, photoUrl='${photo.photoUrl}'")
                }
                Result.success(photos)
            } else {
                val errorMsg = "Error obteniendo fotos: ${response.code()} - ${response.message()}"
                android.util.Log.e("WalkRepository", errorMsg)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            android.util.Log.e("WalkRepository", "Exception fetching photos: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun submitReview(id: Int, rating: Int, comment: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.submitReview(id, ReviewRequest(rating, comment))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error enviando review: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

