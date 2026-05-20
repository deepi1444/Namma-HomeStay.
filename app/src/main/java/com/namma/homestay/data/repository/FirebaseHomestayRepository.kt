package com.namma.homestay.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import com.namma.homestay.data.models.*
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Custom Task Awaiter to convert Firebase Tasks to clean Kotlin Coroutine Suspend Functions
suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) {
            cont.resume(task.result)
        } else {
            cont.resumeWithException(task.exception ?: Exception("Firebase task failed"))
        }
    }
}

class FirebaseHomestayRepository : HomestayRepository {

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    override suspend fun loginUser(email: String, password: String): Result<UserSession> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user ?: throw Exception("Auth failed: User is null")
            
            // Retrieve User Role from Firestore
            val userDoc = db.collection("users").document(user.uid).get().await()
            val role = userDoc.getString("role") ?: "TRAVELER"
            
            val session = UserSession(id = user.uid, email = email, role = role)
            Result.success(session)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signupUser(email: String, password: String, role: String): Result<UserSession> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user ?: throw Exception("Signup failed: User is null")
            
            // Save User Details and Role to Firestore
            val userData = mapOf("email" to email, "role" to role, "uid" to user.uid)
            db.collection("users").document(user.uid).set(userData).await()
            
            val session = UserSession(id = user.uid, email = email, role = role)
            
            // If they signed up as a host, instantly initialize an empty homestay profile in Firestore
            if (role == "HOST") {
                val newProfile = HomestayProfile(
                    id = "hs_${user.uid}",
                    hostId = user.uid,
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
                db.collection("homestays").document("hs_${user.uid}").set(newProfile).await()
            }
            
            Result.success(session)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUserSession(): UserSession? {
        val user = auth.currentUser ?: return null
        return try {
            val userDoc = db.collection("users").document(user.uid).get().await()
            val role = userDoc.getString("role") ?: "TRAVELER"
            UserSession(id = user.uid, email = user.email ?: "", role = role)
        } catch (e: Exception) {
            UserSession(id = user.uid, email = user.email ?: "", role = "TRAVELER")
        }
    }

    override fun logoutUser() {
        auth.signOut()
    }

    override suspend fun getProfileForHost(hostId: String): Result<HomestayProfile?> {
        return try {
            val snapshot = db.collection("homestays")
                .whereEqualTo("hostId", hostId)
                .get()
                .await()
            val profile = snapshot.documents.firstOrNull()?.toObject<HomestayProfile>()
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProfile(homestayId: String): Result<HomestayProfile?> {
        return try {
            val doc = db.collection("homestays").document(homestayId).get().await()
            val profile = doc.toObject<HomestayProfile>()
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveProfile(profile: HomestayProfile): Result<Unit> {
        return try {
            val docId = if (profile.id.isEmpty()) "hs_${profile.hostId}" else profile.id
            val finalProfile = profile.copy(id = docId)
            db.collection("homestays").document(docId).set(finalProfile).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAllHomestays(): Result<List<HomestayProfile>> {
        return try {
            val snapshot = db.collection("homestays").get().await()
            val list = snapshot.documents.mapNotNull { it.toObject<HomestayProfile>() }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMenu(hostId: String): Result<List<MenuItem>> {
        return try {
            val snapshot = db.collection("menus")
                .whereEqualTo("hostId", hostId)
                .get()
                .await()
            val list = snapshot.documents.mapNotNull { it.toObject<MenuItem>() }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveMenuItem(item: MenuItem): Result<Unit> {
        return try {
            val docId = if (item.id.isEmpty()) db.collection("menus").document().id else item.id
            val finalItem = item.copy(id = docId)
            db.collection("menus").document(docId).set(finalItem).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateMenuItemAvailability(itemId: String, isAvailable: Boolean): Result<Unit> {
        return try {
            db.collection("menus").document(itemId).update("isAvailable", isAvailable).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteMenuItem(itemId: String): Result<Unit> {
        return try {
            db.collection("menus").document(itemId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateRoomStatus(hostId: String, isAvailable: Boolean, pricePerNight: Double): Result<Unit> {
        return try {
            val profileResult = getProfileForHost(hostId)
            val profile = profileResult.getOrNull() ?: throw Exception("Profile not found")
            val updated = profile.copy(isAvailable = isAvailable, pricePerNight = pricePerNight)
            saveProfile(updated).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getInquiriesForHost(hostId: String): Result<List<Inquiry>> {
        return try {
            val profileResult = getProfileForHost(hostId)
            val profile = profileResult.getOrNull() ?: return Result.success(emptyList())
            val snapshot = db.collection("inquiries")
                .whereEqualTo("homestayId", profile.id)
                .get()
                .await()
            val list = snapshot.documents.mapNotNull { it.toObject<Inquiry>() }
                .sortedByDescending { it.timestamp }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendInquiry(inquiry: Inquiry): Result<Unit> {
        return try {
            val docId = db.collection("inquiries").document().id
            val finalInq = inquiry.copy(id = docId)
            db.collection("inquiries").document(docId).set(finalInq).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateInquiryStatus(inquiryId: String, status: String): Result<Unit> {
        return try {
            db.collection("inquiries").document(inquiryId).update("status", status).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTouristSpots(hostId: String): Result<List<TouristSpot>> {
        return try {
            val snapshot = db.collection("tourist_spots")
                .whereEqualTo("hostId", hostId)
                .get()
                .await()
            val list = snapshot.documents.mapNotNull { it.toObject<TouristSpot>() }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveTouristSpot(spot: TouristSpot): Result<Unit> {
        return try {
            val docId = if (spot.id.isEmpty()) db.collection("tourist_spots").document().id else spot.id
            val finalSpot = spot.copy(id = docId)
            db.collection("tourist_spots").document(docId).set(finalSpot).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
