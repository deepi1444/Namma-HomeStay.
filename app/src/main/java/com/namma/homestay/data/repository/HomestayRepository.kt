package com.namma.homestay.data.repository

import com.namma.homestay.data.models.*

interface HomestayRepository {
    // Auth
    suspend fun loginUser(email: String, password: String): Result<UserSession>
    suspend fun signupUser(email: String, password: String, role: String): Result<UserSession>
    suspend fun getCurrentUserSession(): UserSession?
    fun logoutUser()

    // Profile Management
    suspend fun getProfileForHost(hostId: String): Result<HomestayProfile?>
    suspend fun getProfile(homestayId: String): Result<HomestayProfile?>
    suspend fun saveProfile(profile: HomestayProfile): Result<Unit>
    suspend fun getAllHomestays(): Result<List<HomestayProfile>>

    // Daily Menu Section
    suspend fun getMenu(hostId: String): Result<List<MenuItem>>
    suspend fun saveMenuItem(item: MenuItem): Result<Unit>
    suspend fun updateMenuItemAvailability(itemId: String, isAvailable: Boolean): Result<Unit>
    suspend fun deleteMenuItem(itemId: String): Result<Unit>

    // Room Availability & Pricing
    suspend fun updateRoomStatus(hostId: String, isAvailable: Boolean, pricePerNight: Double): Result<Unit>

    // Inquiry Box
    suspend fun getInquiriesForHost(hostId: String): Result<List<Inquiry>>
    suspend fun sendInquiry(inquiry: Inquiry): Result<Unit>
    suspend fun updateInquiryStatus(inquiryId: String, status: String): Result<Unit>

    // Local Guide Section
    suspend fun getTouristSpots(hostId: String): Result<List<TouristSpot>>
    suspend fun saveTouristSpot(spot: TouristSpot): Result<Unit>
}
