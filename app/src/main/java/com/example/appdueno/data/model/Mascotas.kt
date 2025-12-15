package com.example.appdueno.data.model

import com.google.gson.annotations.SerializedName

data class Pet(
    val id: Int,
    val name: String?,
    @SerializedName("species")
    val type: String?,
    val notes: String?,
    @SerializedName("photoUrl")
    val photoUrl: String?,
    @SerializedName("owner_id")
    val ownerId: Int
)

data class PetRequest(
    val name: String,
    val type: String,
    val notes: String?
)
