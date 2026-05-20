package com.namma.homestay.data.repository

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp

object RepositoryProvider {
    private var repository: HomestayRepository? = null

    fun getRepository(context: Context): HomestayRepository {
        if (repository == null) {
            repository = try {
                // Check if Firebase was successfully initialized.
                // FirebaseApp.getInstance() will throw an IllegalStateException if google-services.json is missing
                // or if the Firebase library was not successfully linked during build.
                FirebaseApp.getInstance()
                Log.d("NammaHomeStay", "RepositoryProvider: Firebase is configured. Using FirebaseHomestayRepository.")
                FirebaseHomestayRepository()
            } catch (e: Exception) {
                Log.w("NammaHomeStay", "RepositoryProvider: Firebase is NOT configured or missing google-services.json (${e.message}). Falling back to MockHomestayRepository.")
                MockHomestayRepository()
            }
        }
        return repository!!
    }
}
