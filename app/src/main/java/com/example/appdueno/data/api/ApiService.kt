package com.example.appdueno.data.api

import com.example.appdueno.data.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @POST("auth/clientlogin")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/clientregister")
    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>

    @GET("me")
    suspend fun getCurrentUser(): Response<User>

    // Owner Profile
    @Multipart
    @POST("owners/photo")
    suspend fun uploadOwnerPhoto(
        @Part photo: MultipartBody.Part
    ): Response<User>

    // Pets
    @GET("pets")
    suspend fun getPets(): Response<List<Pet>>

    @POST("pets")
    suspend fun createPet(@Body request: PetRequest): Response<Pet>

    @PUT("pets/{id}")
    suspend fun updatePet(@Path("id") id: Int, @Body request: PetRequest): Response<Pet>

    @DELETE("pets/{id}")
    suspend fun deletePet(@Path("id") id: Int): Response<Unit>

    @Multipart
    @POST("pets/{id}/photo")
    suspend fun uploadPetPhoto(
        @Path("id") id: Int,
        @Part photo: MultipartBody.Part
    ): Response<Pet>

    // Walkers
    @POST("walkers/nearby")
    suspend fun getNearbyWalkers(@Body request: NearbyWalkersRequest): Response<List<Walker>>

    @GET("walkers/{id}")
    suspend fun getWalkerById(@Path("id") id: Int): Response<Walker>

    // NUEVO: Para obtener paseadores DISPONIBLES
    @GET("walkers/available")
    suspend fun getAvailableWalkers(): Response<List<Walker>>

    // NUEVO: Para obtener paseadores cercanos y disponibles
    @POST("walkers/nearby/available")
    suspend fun getNearbyAvailableWalkers(@Body request: NearbyWalkersRequest): Response<List<Walker>>

    // Walks
    @GET("walks")
    suspend fun getWalks(): Response<List<Walk>>

    @GET("walks/{id}")
    suspend fun getWalkById(@Path("id") id: Int): Response<Walk>

    @POST("walks")
    suspend fun createWalk(@Body request: WalkRequest): Response<Walk>

    @GET("walks/{id}/photos")
    suspend fun getWalkPhotos(@Path("id") id: Int): Response<List<WalkPhoto>>

    @POST("walks/{id}/review")
    suspend fun submitReview(@Path("id") id: Int, @Body request: ReviewRequest): Response<Unit>

    // Addresses
    @GET("addresses")
    suspend fun getAddresses(): Response<List<Address>>

    @POST("addresses")
    suspend fun createAddress(@Body request: AddressRequest): Response<Address>

    @DELETE("addresses/{id}")
    suspend fun deleteAddress(@Path("id") id: Int): Response<Unit>
}