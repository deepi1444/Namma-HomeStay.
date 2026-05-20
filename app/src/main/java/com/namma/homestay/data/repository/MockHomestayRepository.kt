package com.namma.homestay.data.repository

import com.namma.homestay.data.models.*
import kotlinx.coroutines.delay

class MockHomestayRepository : HomestayRepository {

    companion object {
        // Static variables persist data across all activities/fragments for the lifetime of the application process.
        private var currentUser: UserSession? = null
        
        private val users = mutableMapOf<String, String>().apply {
            put("host@namma.com", "password123")
            put("traveler@namma.com", "password123")
        }
        
        private val userRoles = mutableMapOf<String, String>().apply {
            put("host@namma.com", "HOST")
            put("traveler@namma.com", "TRAVELER")
        }

        private var homestays = mutableListOf<HomestayProfile>().apply {
            add(
                HomestayProfile(
                    id = "giri_mane_1",
                    hostId = "host@namma.com",
                    name = "Giri Mane Malnad Homestay",
                    description = "Welcome to Giri Mane! Nestled inside a lush, green organic coffee estate in the hills of Chikmagalur. We offer homemade traditional Malnad meals, fresh organic estate coffee, guided estate walks, and pristine quietude.",
                    location = "Mullayanagiri Foothills, Chikmagalur, Karnataka",
                    contactNumber = "+91 94812 34567",
                    roomPhotoUrl = "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=500", // cozy estate cottage
                    toiletPhotoUrl = "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?w=500", // clean tiled western toilet
                    farmPhotoUrl = "https://images.unsplash.com/photo-1500382017468-9049fed747ef?w=500", // lush green hills
                    cleanlinessChecklist = mapOf(
                        "Fresh Linen & Clean Bedding" to true,
                        "Private Attached Tiled Toilet" to true,
                        "Hot Water for Bathing (Geyser/Boiler)" to true,
                        "Safe Filtered Drinking Water" to true,
                        "Daily Room & Toilet Sanitization" to true
                    ),
                    pricePerNight = 1800.0,
                    isAvailable = true
                )
            )
        }

        private var menuItems = mutableListOf<MenuItem>().apply {
            add(MenuItem("m1", "host@namma.com", "Traditional Akki Rotti (Rice Bread)", isVeg = true, isAvailable = true))
            add(MenuItem("m2", "host@namma.com", "Spicy Bamboo Shoot Curry", isVeg = true, isAvailable = true))
            add(MenuItem("m3", "host@namma.com", "Malnad Organic Estate Filter Coffee", isVeg = true, isAvailable = true))
            add(MenuItem("m4", "host@namma.com", "Kadubu & Local Curry (Meals)", isVeg = true, isAvailable = true))
            add(MenuItem("m5", "host@namma.com", "Home-style Estate Chicken Curry", isVeg = false, isAvailable = true))
        }

        private var touristSpots = mutableListOf<TouristSpot>().apply {
            add(
                TouristSpot(
                    id = "s1",
                    hostId = "host@namma.com",
                    title = "Hebbe Waterfalls",
                    description = "A magnificent two-tiered waterfall hidden inside coffee plantation estates. The cold mountain water is perfect for a rejuvenating splash. (12 km away)",
                    photoUrl = "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?w=500" // forest nature
                )
            )
            add(
                TouristSpot(
                    id = "s2",
                    hostId = "host@namma.com",
                    title = "Mullayanagiri Sunset Point",
                    description = "The highest peak in Karnataka offering breathtaking panoramic views of low-hanging clouds floating over green valleys. Incredible sunset views. (18 km away)",
                    photoUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=500" // valley sunset
                )
            )
        }

        private var inquiries = mutableListOf<Inquiry>().apply {
            add(
                Inquiry(
                    id = "inq1",
                    homestayId = "giri_mane_1",
                    homestayName = "Giri Mane Malnad Homestay",
                    travelerName = "Rohan Sharma",
                    travelerPhone = "+91 98765 43210",
                    checkInDate = "2026-05-25",
                    guestCount = 3,
                    message = "Namaskara! We are 3 friends wanting to visit Mullayanagiri. Is local style Chicken Curry and Akki Rotti available for dinner on Monday? Also is there safe parking?",
                    timestamp = System.currentTimeMillis() - 7200000,
                    status = "PENDING"
                )
            )
            add(
                Inquiry(
                    id = "inq2",
                    homestayId = "giri_mane_1",
                    homestayName = "Giri Mane Malnad Homestay",
                    travelerName = "Anjali Rao",
                    travelerPhone = "+91 87654 32109",
                    checkInDate = "2026-06-01",
                    guestCount = 2,
                    message = "Hello, my parents are elderly. Just wanted to double check if the western toilet has support hand-rails and is completely clean. Thank you!",
                    timestamp = System.currentTimeMillis() - 36000000,
                    status = "PENDING"
                )
            )
        }
    }

    override suspend fun loginUser(email: String, password: String): Result<UserSession> {
        delay(600) // Mimic network delay
        val storedPassword = users[email]
        return if (storedPassword != null && storedPassword == password) {
            val role = userRoles[email] ?: "TRAVELER"
            val session = UserSession(id = email, email = email, role = role)
            currentUser = session
            Result.success(session)
        } else {
            Result.failure(Exception("Incorrect email or password. Try host@namma.com or traveler@namma.com with password123!"))
        }
    }

    override suspend fun signupUser(email: String, password: String, role: String): Result<UserSession> {
        delay(600)
        return if (users.containsKey(email)) {
            Result.failure(Exception("User already exists!"))
        } else {
            users[email] = password
            userRoles[email] = role
            val session = UserSession(id = email, email = email, role = role)
            currentUser = session
            
            // If they signed up as a host, instantly create an empty homestay profile for them
            if (role == "HOST") {
                val newProfile = HomestayProfile(
                    id = "homestay_${System.currentTimeMillis()}",
                    hostId = email,
                    name = "Namma Green Homestay",
                    description = "Welcome! Add your beautiful description here.",
                    location = "Western Ghats, Karnataka",
                    contactNumber = "+91 90000 00000",
                    roomPhotoUrl = "",
                    toiletPhotoUrl = "",
                    farmPhotoUrl = "",
                    cleanlinessChecklist = mapOf(
                        "Fresh Linen & Clean Bedding" to false,
                        "Private Attached Tiled Toilet" to false,
                        "Hot Water for Bathing (Geyser/Boiler)" to false,
                        "Safe Filtered Drinking Water" to false,
                        "Daily Room & Toilet Sanitization" to false
                    ),
                    pricePerNight = 1000.0,
                    isAvailable = true
                )
                homestays.add(newProfile)
            }
            Result.success(session)
        }
    }

    override suspend fun getCurrentUserSession(): UserSession? {
        return currentUser
    }

    override fun logoutUser() {
        currentUser = null
    }

    override suspend fun getProfileForHost(hostId: String): Result<HomestayProfile?> {
        delay(300)
        val profile = homestays.find { it.hostId == hostId }
        return Result.success(profile)
    }

    override suspend fun getProfile(homestayId: String): Result<HomestayProfile?> {
        delay(300)
        val profile = homestays.find { it.id == homestayId }
        return Result.success(profile)
    }

    override suspend fun saveProfile(profile: HomestayProfile): Result<Unit> {
        delay(400)
        val index = homestays.indexOfFirst { it.hostId == profile.hostId }
        if (index != -1) {
            homestays[index] = profile
        } else {
            homestays.add(profile)
        }
        return Result.success(Unit)
    }

    override suspend fun getAllHomestays(): Result<List<HomestayProfile>> {
        delay(400)
        return Result.success(homestays)
    }

    override suspend fun getMenu(hostId: String): Result<List<MenuItem>> {
        delay(300)
        val items = menuItems.filter { it.hostId == hostId }
        return Result.success(items)
    }

    override suspend fun saveMenuItem(item: MenuItem): Result<Unit> {
        delay(300)
        val index = menuItems.indexOfFirst { it.id == item.id }
        if (index != -1) {
            menuItems[index] = item
        } else {
            val finalItem = if (item.id.isEmpty()) item.copy(id = "item_${System.currentTimeMillis()}") else item
            menuItems.add(finalItem)
        }
        return Result.success(Unit)
    }

    override suspend fun updateMenuItemAvailability(itemId: String, isAvailable: Boolean): Result<Unit> {
        delay(200)
        val index = menuItems.indexOfFirst { it.id == itemId }
        if (index != -1) {
            menuItems[index] = menuItems[index].copy(isAvailable = isAvailable)
        }
        return Result.success(Unit)
    }

    override suspend fun deleteMenuItem(itemId: String): Result<Unit> {
        delay(200)
        menuItems.removeAll { it.id == itemId }
        return Result.success(Unit)
    }

    override suspend fun updateRoomStatus(hostId: String, isAvailable: Boolean, pricePerNight: Double): Result<Unit> {
        delay(300)
        val index = homestays.indexOfFirst { it.hostId == hostId }
        if (index != -1) {
            homestays[index] = homestays[index].copy(
                isAvailable = isAvailable,
                pricePerNight = pricePerNight
            )
            return Result.success(Unit)
        }
        return Result.failure(Exception("Homestay profile not initialized yet. Please save your profile first!"))
    }

    override suspend fun getInquiriesForHost(hostId: String): Result<List<Inquiry>> {
        delay(300)
        // Find the host's homestay id
        val homestay = homestays.find { it.hostId == hostId } ?: return Result.success(emptyList())
        val inqs = inquiries.filter { it.homestayId == homestay.id }.sortedByDescending { it.timestamp }
        return Result.success(inqs)
    }

    override suspend fun sendInquiry(inquiry: Inquiry): Result<Unit> {
        delay(400)
        val finalInq = if (inquiry.id.isEmpty()) inquiry.copy(id = "inq_${System.currentTimeMillis()}") else inquiry
        inquiries.add(finalInq)
        return Result.success(Unit)
    }

    override suspend fun updateInquiryStatus(inquiryId: String, status: String): Result<Unit> {
        delay(200)
        val index = inquiries.indexOfFirst { it.id == inquiryId }
        if (index != -1) {
            inquiries[index] = inquiries[index].copy(status = status)
        }
        return Result.success(Unit)
    }

    override suspend fun getTouristSpots(hostId: String): Result<List<TouristSpot>> {
        delay(300)
        val spots = touristSpots.filter { it.hostId == hostId }
        return Result.success(spots)
    }

    override suspend fun saveTouristSpot(spot: TouristSpot): Result<Unit> {
        delay(300)
        val index = touristSpots.indexOfFirst { it.id == spot.id }
        if (index != -1) {
            touristSpots[index] = spot
        } else {
            val finalSpot = if (spot.id.isEmpty()) spot.copy(id = "spot_${System.currentTimeMillis()}") else spot
            touristSpots.add(finalSpot)
        }
        return Result.success(Unit)
    }
}
