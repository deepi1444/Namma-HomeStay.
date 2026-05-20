package com.namma.homestay.data.models

data class UserSession(
    val id: String = "",
    val email: String = "",
    val role: String = "" // "HOST" | "TRAVELER"
)

data class HomestayProfile(
    val id: String = "",
    val hostId: String = "",
    val name: String = "",
    val description: String = "",
    val location: String = "",
    val contactNumber: String = "",
    val roomPhotoUrl: String = "",
    val toiletPhotoUrl: String = "",
    val farmPhotoUrl: String = "",
    val cleanlinessChecklist: Map<String, Boolean> = emptyMap(),
    val pricePerNight: Double = 0.0,
    val isAvailable: Boolean = true
)

data class MenuItem(
    val id: String = "",
    val hostId: String = "",
    val name: String = "",
    val isVeg: Boolean = true,
    val isAvailable: Boolean = true
)

data class TouristSpot(
    val id: String = "",
    val hostId: String = "",
    val title: String = "",
    val description: String = "",
    val photoUrl: String = ""
)

data class Inquiry(
    val id: String = "",
    val homestayId: String = "",
    val homestayName: String = "",
    val travelerName: String = "",
    val travelerPhone: String = "",
    val checkInDate: String = "",
    val guestCount: Int = 1,
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "PENDING" // "PENDING", "CALL_MADE"
)
