package com.namma.homestay.ui.traveler

import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.namma.homestay.R
import com.namma.homestay.data.models.HomestayProfile
import com.namma.homestay.databinding.ItemHomestayCardBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

class HomestayAdapter(
    private var allHomestays: List<HomestayProfile>,
    private val scope: CoroutineScope,
    private val onItemClicked: (HomestayProfile) -> Unit
) : RecyclerView.Adapter<HomestayAdapter.HomestayViewHolder>() {

    private var filteredList: List<HomestayProfile> = allHomestays

    inner class HomestayViewHolder(val binding: ItemHomestayCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomestayViewHolder {
        val binding = ItemHomestayCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HomestayViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HomestayViewHolder, position: Int) {
        val profile = filteredList[position]
        holder.binding.tvCardName.text = profile.name
        holder.binding.tvCardLocation.text = profile.location
        holder.binding.tvCardPrice.text = "₹${profile.pricePerNight.toInt()} / night"

        // Availability Badge Customizer
        if (profile.isAvailable) {
            holder.binding.tvCardAvailability.text = "AVAILABLE TODAY"
            holder.binding.tvCardAvailability.setBackgroundColor(holder.itemView.resources.getColor(R.color.green, null))
        } else {
            holder.binding.tvCardAvailability.text = "FULLY BOOKED"
            holder.binding.tvCardAvailability.setBackgroundColor(holder.itemView.resources.getColor(R.color.red, null))
        }

        // Amenities Text Builder
        val toiletClean = profile.cleanlinessChecklist["Private Attached Tiled Toilet"] == true
        val hotWater = profile.cleanlinessChecklist["Hot Water for Bathing (Geyser/Boiler)"] == true
        val safeWater = profile.cleanlinessChecklist["Safe Filtered Drinking Water"] == true
        
        val amenities = mutableListOf<String>()
        if (toiletClean) amenities.add("✓ Attached Western Toilet")
        if (hotWater) amenities.add("✓ Hot Bathing Water")
        if (safeWater) amenities.add("✓ Safe Filtered Water")
        if (amenities.isEmpty()) {
            holder.binding.tvCardAmenities.text = "✓ Cozy Rooms  ✓ Homely Environment"
        } else {
            holder.binding.tvCardAmenities.text = amenities.joinToString("   ")
        }

        // Load Banner Image (Prefers Surroundings Farm Photo, falls back to Room, then default gallery)
        val photoUrl = profile.farmPhotoUrl.ifEmpty { profile.roomPhotoUrl }
        holder.binding.ivCardImage.setImageResource(android.drawable.ic_menu_gallery)
        if (photoUrl.isNotEmpty()) {
            holder.binding.ivCardImage.loadUrl(photoUrl)
        }

        // Tap listener
        holder.itemView.setOnClickListener {
            onItemClicked(profile)
        }
    }

    override fun getItemCount(): Int = filteredList.size

    fun updateList(newList: List<HomestayProfile>) {
        allHomestays = newList
        filteredList = newList
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            allHomestays
        } else {
            allHomestays.filter {
                it.name.contains(query, ignoreCase = true) || it.location.contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }

    // Zero-Dependency coroutine based image loader
    private fun ImageView.loadUrl(url: String) {
        if (url.startsWith("http")) {
            scope.launch(Dispatchers.IO) {
                try {
                    val stream = URL(url).openStream()
                    val bitmap = BitmapFactory.decodeStream(stream)
                    withContext(Dispatchers.Main) {
                        setImageBitmap(bitmap)
                    }
                } catch (e: Exception) {
                    // Suppress and keep default image placeholder
                }
            }
        } else {
            try {
                setImageURI(Uri.parse(url))
            } catch (e: Exception) {
                // Fallback
            }
        }
    }
}
