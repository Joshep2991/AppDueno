package com.example.appdueno.data.model

import com.google.gson.annotations.SerializedName

data class Address(
    val id: Int,
    @SerializedName("owner_id")
    val ownerId: Int? = null,
    val label: String,
    val address: String,
    val lat: String,
    val lng: String
)

data class AddressRequest(
    val label: String,
    val address: String,
    val latitude: String,
    val longitude: String
)

