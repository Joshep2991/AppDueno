package com.example.appdueno.data.repository

import com.example.appdueno.data.api.RetrofitClient
import com.example.appdueno.data.model.Address
import com.example.appdueno.data.model.AddressRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RepoDireccion {

    suspend fun getAddresses(): Result<List<Address>> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.getAddresses()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error al obtener direcciones: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createAddress(request: AddressRequest): Result<Address> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.createAddress(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al crear dirección: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitClient.apiService.deleteAddress(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al eliminar dirección: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

