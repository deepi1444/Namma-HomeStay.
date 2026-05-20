package com.namma.homestay.ui.traveler

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.namma.homestay.R
import com.namma.homestay.data.models.*
import com.namma.homestay.data.repository.RepositoryProvider
import com.namma.homestay.databinding.ActivityHomestayDetailBinding
import com.namma.homestay.databinding.DialogSendInquiryBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

class HomestayDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomestayDetailBinding
    private lateinit var homestayId: String
    private lateinit var hostId: String
    private var currentProfile: HomestayProfile? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomestayDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        homestayId = intent.getStringExtra("HOMESTAY_ID") ?: ""
        hostId = intent.getStringExtra("HOST_ID") ?: ""
        
        val repository = RepositoryProvider.getRepository(this)

        binding.ivDetailBack.setOnClickListener {
            finish()
        }

        // Fetch Homestay Details
        lifecycleScope.launch {
            val result = repository.getProfile(homestayId)
            if (result.isSuccess) {
                val profile = result.getOrNull()
                if (profile != null) {
                    currentProfile = profile
                    populateProfileDetails(profile)
                }
            } else {
                Toast.makeText(this@HomestayDetailActivity, "Failed to load homestay details", Toast.LENGTH_SHORT).show()
            }
        }

        // Load today's food menu list
        lifecycleScope.launch {
            val result = repository.getMenu(hostId)
            if (result.isSuccess) {
                populateMenuList(result.getOrDefault(emptyList()))
            }
        }

        // Load tourist spots
        lifecycleScope.launch {
            val result = repository.getTouristSpots(hostId)
            if (result.isSuccess) {
                populateTouristSpots(result.getOrDefault(emptyList()))
            }
        }

        // Call Host Button
        binding.btnDetailCallHost.setOnClickListener {
            val phone = currentProfile?.contactNumber ?: ""
            if (phone.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                startActivity(intent)
            } else {
                Toast.makeText(this, "Host phone number not registered yet!", Toast.LENGTH_SHORT).show()
            }
        }

        // Send Inquiry Button
        binding.btnDetailSendInquiry.setOnClickListener {
            showSendInquiryDialog(repository)
        }
    }

    private fun populateProfileDetails(profile: HomestayProfile) {
        binding.tvDetailName.text = profile.name
        binding.tvDetailLocation.text = profile.location
        binding.tvDetailDescription.text = profile.description
        binding.tvDetailPrice.text = "₹${profile.pricePerNight.toInt()}"

        // Availability Badge Customizer
        if (profile.isAvailable) {
            binding.tvDetailAvailabilityStatus.text = "ROOMS AVAILABLE TODAY"
            binding.tvDetailAvailabilityStatus.setTextColor(resources.getColor(R.color.green, theme))
        } else {
            binding.tvDetailAvailabilityStatus.text = "FULLY BOOKED TODAY"
            binding.tvDetailAvailabilityStatus.setTextColor(resources.getColor(R.color.red, theme))
        }

        // Main Image Loader
        val bannerUrl = profile.farmPhotoUrl.ifEmpty { profile.roomPhotoUrl }
        if (bannerUrl.isNotEmpty()) {
            binding.ivDetailMainImage.loadUrl(bannerUrl)
        } else {
            binding.ivDetailMainImage.setImageResource(android.drawable.ic_menu_gallery)
        }

        // Toilet washroom photo showcase
        if (profile.toiletPhotoUrl.isNotEmpty()) {
            binding.cardToiletShowcase.visibility = View.VISIBLE
            binding.ivDetailToiletImage.loadUrl(profile.toiletPhotoUrl)
        } else {
            // Hide the washroom photo card cleanly if the host hasn't uploaded one
            binding.cardToiletShowcase.visibility = View.GONE
        }

        // Checklist loader: Show ONLY verified ticked features
        binding.layoutChecklistContainer.removeAllViews()
        var hasChecklistItems = false
        profile.cleanlinessChecklist.forEach { (item, isChecked) ->
            if (isChecked) {
                hasChecklistItems = true
                val checkView = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_1, binding.layoutChecklistContainer, false) as TextView
                checkView.text = "✓  $item"
                checkView.setTextColor(resources.getColor(R.color.primary, theme))
                checkView.setPadding(0, 8, 0, 8)
                checkView.textSize = 14sp
                binding.layoutChecklistContainer.addView(checkView)
            }
        }
        if (!hasChecklistItems) {
            val emptyView = TextView(this).apply {
                text = "✓ Homely atmosphere & Friendly rural hosts"
                setTextColor(resources.getColor(R.color.primary, theme))
                textSize = 14sp
                setPadding(0, 8, 0, 8)
            }
            binding.layoutChecklistContainer.addView(emptyView)
        }
    }

    private fun populateMenuList(menu: List<MenuItem>) {
        binding.layoutMenuContainer.removeAllViews()
        if (menu.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "Fresh home-cooked local meals available on order."
                setTextColor(resources.getColor(R.color.text_secondary, theme))
                textSize = 14sp
                setPadding(0, 8, 0, 8)
            }
            binding.layoutMenuContainer.addView(emptyView)
            return
        }

        menu.forEach { item ->
            val itemView = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_1, binding.layoutMenuContainer, false) as TextView
            val typeTag = if (item.isVeg) "(Veg)" else "(Non-Veg)"
            val availability = if (item.isAvailable) "Available Today" else "Not Available"
            val colorStr = if (item.isVeg) "#388E3C" else "#D84315"
            
            itemView.text = "•  ${item.name} $typeTag — $availability"
            itemView.setTextColor(android.graphics.Color.parseColor(colorStr))
            itemView.setPadding(0, 10, 0, 10)
            itemView.textSize = 14sp
            
            // Strike through if food not available
            if (!item.isAvailable) {
                itemView.paintFlags = itemView.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                itemView.alpha = 0.5f
            }
            
            binding.layoutMenuContainer.addView(itemView)
        }
    }

    private fun populateTouristSpots(spots: List<TouristSpot>) {
        binding.layoutSpotsContainer.removeAllViews()
        if (spots.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "Cozy farm walks and nature trails immediately surrounding the homestay."
                setTextColor(resources.getColor(R.color.text_secondary, theme))
                textSize = 14sp
                setPadding(0, 8, 0, 8)
            }
            binding.layoutSpotsContainer.addView(emptyView)
            return
        }

        spots.forEach { spot ->
            val spotLayout = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_2, binding.layoutSpotsContainer, false)
            val titleView = spotLayout.findViewById<TextView>(android.R.id.text1)
            val descView = spotLayout.findViewById<TextView>(android.R.id.text2)

            titleView.text = "★  ${spot.title}"
            titleView.textStyle = android.graphics.Typeface.BOLD
            titleView.setTextColor(resources.getColor(R.color.text_primary, theme))
            titleView.textSize = 15sp

            descView.text = spot.description
            descView.setTextColor(resources.getColor(R.color.text_secondary, theme))
            descView.textSize = 12sp
            descView.setPadding(24, 4, 0, 12)

            binding.layoutSpotsContainer.addView(spotLayout)
        }
    }

    private fun showSendInquiryDialog(repository: com.namma.homestay.data.repository.HomestayRepository) {
        val dialogBinding = DialogSendInquiryBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        // Set default values if known
        dialogBinding.etInqDate.setText("2026-05-25")

        dialogBinding.btnInqCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnInqSubmit.setOnClickListener {
            val name = dialogBinding.etInqName.text.toString().trim()
            val phone = dialogBinding.etInqPhone.text.toString().trim()
            val date = dialogBinding.etInqDate.text.toString().trim()
            val guestsStr = dialogBinding.etInqGuests.text.toString().trim()
            val message = dialogBinding.etInqMessage.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || date.isEmpty() || guestsStr.isEmpty()) {
                Toast.makeText(this, "Please fill out all booking details!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val guests = guestsStr.toIntOrNull() ?: 2

            dialogBinding.btnInqSubmit.isEnabled = false
            dialogBinding.btnInqSubmit.text = "Sending..."

            lifecycleScope.launch {
                val inquiry = Inquiry(
                    homestayId = homestayId,
                    homestayName = currentProfile?.name ?: "Namma Homestay",
                    travelerName = name,
                    travelerPhone = phone,
                    checkInDate = date,
                    guestCount = guests,
                    message = message,
                    status = "PENDING"
                )
                val result = repository.sendInquiry(inquiry)
                dialog.dismiss()

                if (result.isSuccess) {
                    Toast.makeText(this@HomestayDetailActivity, "Inquiry sent! The host will call you back soon.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@HomestayDetailActivity, "Failed to send inquiry: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        dialog.show()
    }

    // Set extension property for text view styling in dynamic inflate
    private var TextView.textStyle: Int
        get() = typeface.style
        set(value) {
            setTypeface(typeface, value)
        }

    // Zero-dependency coroutine based image loader
    private fun ImageView.loadUrl(url: String) {
        if (url.startsWith("http")) {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val stream = URL(url).openStream()
                    val bitmap = BitmapFactory.decodeStream(stream)
                    withContext(Dispatchers.Main) {
                        setImageBitmap(bitmap)
                    }
                } catch (e: Exception) {
                    // Fail silently and let default display
                }
            }
        } else {
            try {
                setImageURI(Uri.parse(url))
            } catch (e: Exception) {
                // Fail silently
            }
        }
    }
}
