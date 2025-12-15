package com.example.appdueno.data.model

import com.google.gson.annotations.SerializedName

data class Walk(
    val id: Int,
    @SerializedName("walker_id")
    val walkerId: Int,
    @SerializedName("pet_id")
    val petId: Int,
    @SerializedName("scheduled_at")
    val scheduledAt: String,
    @SerializedName("duration_minutes")
    val durationMinutes: Int,
    @SerializedName("user_address_id")
    val userAddressId: Int?,
    val notes: String?,
    val status: String,
    @SerializedName("started_at")
    val startedAt: String?,
    @SerializedName("ended_at")
    val endedAt: String?,
    val walker: Walker?,
    val pet: Pet?,
    val address: Address?,
    val locations: List<WalkLocation>?,
    val photos: List<WalkPhoto>?,
    val review: WalkReview?
)

data class WalkLocation(
    val id: Int,
    @SerializedName("walk_id")
    val walkId: Int,
    val lat: String,
    val lng: String,
    @SerializedName("recorded_at")
    val recordedAt: String
)

data class WalkReview(
    val id: Int,
    @SerializedName("walk_id")
    val walkId: Int,
    val rating: Int,
    val comment: String
)

// Mantener RoutePoint por compatibilidad si se usa en algún lugar
@Deprecated("Use WalkLocation instead")
data class RoutePoint(
    val latitude: String,
    val longitude: String,
    @SerializedName("recorded_at")
    val recordedAt: String
)

data class WalkRequest(
    @SerializedName("walker_id")
    val walkerId: Int,
    @SerializedName("pet_id")
    val petId: Int,
    @SerializedName("scheduled_at")
    val scheduledAt: String,
    @SerializedName("duration_minutes")
    val durationMinutes: Int,
    @SerializedName("user_address_id")
    val userAddressId: Int?,
    val notes: String?
)

data class ReviewRequest(
    val rating: Int,
    val comment: String
)

data class WalkPhoto(
    val id: Int,
    @SerializedName("walk_id")
    val walkId: Int,
    val photo: String?,
    @SerializedName("taken_at")
    val takenAt: String?,
    @SerializedName("photoUrl")
    val photoUrl: String?
)

