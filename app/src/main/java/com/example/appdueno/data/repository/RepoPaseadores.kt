package com.example.appdueno.data.repository

import com.example.appdueno.data.api.RetrofitClient
import com.example.appdueno.data.model.NearbyWalkersRequest
import com.example.appdueno.data.model.Walker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RepoPaseadores {

    suspend fun getNearbyWalkers(latitude: String, longitude: String): Result<List<Walker>> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.getNearbyWalkers(NearbyWalkersRequest(latitude, longitude))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error obteniendo paseadores: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWalkerById(id: Int): Result<Walker> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.getWalkerById(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error obteniendo paseador: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

