package com.example.appdueno.data.model

import com.google.gson.annotations.SerializedName

data class Walker(
    val id: Int,
    val name: String,
    val email: String?,
    val role: String?,
    @SerializedName("photoUrl")
    val photoUrl: String?,
    val extras: WalkerExtras?,
    // Campos adicionales para compatibilidad con endpoint de nearby walkers
    val latitude: String?,
    val longitude: String?,
    @SerializedName("is_available")
    val isAvailable: Boolean?
)

data class WalkerExtras(
    @SerializedName("price_hour")
    val priceHour: String?,
    @SerializedName("rating_summary")
    val ratingSummary: Double?
)

data class NearbyWalkersRequest(
    val latitude: String,
    val longitude: String
)

