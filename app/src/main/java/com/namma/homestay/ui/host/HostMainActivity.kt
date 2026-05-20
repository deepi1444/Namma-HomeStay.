package com.namma.homestay.ui.host

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.namma.homestay.R
import com.namma.homestay.data.models.*
import com.namma.homestay.data.repository.RepositoryProvider
import com.namma.homestay.databinding.ActivityHostMainBinding
import com.namma.homestay.ui.auth.LoginActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

class HostMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHostMainBinding
    private lateinit var hostEmail: String
    private var currentProfile: HomestayProfile? = null

    // Photo picking state
    private var activePhotoSlot = "" // "ROOM" | "TOILET" | "FARM"
    private var localRoomPhotoUrl = ""
    private var localToiletPhotoUrl = ""
    private var localFarmPhotoUrl = ""

    // Adapters
    private lateinit var menuAdapter: MenuAdapter
    private lateinit var guideAdapter: GuideAdapter
    private lateinit var inquiryAdapter: InquiryAdapter

    // Modern android photo picker contract (100% permissionless & secure)
    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val uriStr = uri.toString()
            // Grant persistent read permission so we can reload this URI even after app restarts
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: Exception) {
                // Ignore if not supportable (e.g. mock URI)
            }

            when (activePhotoSlot) {
                "ROOM" -> {
                    binding.ivRoomPhoto.setImageURI(uri)
                    binding.tvRoomPhotoStatus.text = "Local photo selected"
                    localRoomPhotoUrl = uriStr
                }
                "TOILET" -> {
                    binding.ivToiletPhoto.setImageURI(uri)
                    binding.tvToiletPhotoStatus.text = "Local photo selected"
                    localToiletPhotoUrl = uriStr
                }
                "FARM" -> {
                    binding.ivFarmPhoto.setImageURI(uri)
                    binding.tvFarmPhotoStatus.text = "Local photo selected"
                    localFarmPhotoUrl = uriStr
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHostMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        hostEmail = intent.getStringExtra("USER_EMAIL") ?: "host@namma.com"
        val repository = RepositoryProvider.getRepository(this)

        // Setup bottom navigation listener
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            hideAllPages()
            when (item.itemId) {
                R.id.nav_profile -> {
                    binding.tvHeaderTitle.text = "My Homestay Profile"
                    binding.layoutProfilePage.visibility = View.VISIBLE
                }
                R.id.nav_menu -> {
                    binding.tvHeaderTitle.text = "Today's Traditional Menu"
                    binding.layoutMenuPage.visibility = View.VISIBLE
                    loadMenu(repository)
                }
                R.id.nav_rooms -> {
                    binding.tvHeaderTitle.text = "Rooms & Availability"
                    binding.layoutRoomsPage.visibility = View.VISIBLE
                }
                R.id.nav_guide -> {
                    binding.tvHeaderTitle.text = "Local Attractions Guide"
                    binding.layoutGuidePage.visibility = View.VISIBLE
                    loadGuideSpots(repository)
                }
                R.id.nav_inquiries -> {
                    binding.tvHeaderTitle.text = "Inquiry Box"
                    binding.layoutInquiriesPage.visibility = View.VISIBLE
                    loadInquiries(repository)
                }
            }
            true
        }

        // ==================== TAB 1: PROFILE OPERATIONS ====================
        // Load initial profile
        lifecycleScope.launch {
            val result = repository.getProfileForHost(hostEmail)
            if (result.isSuccess) {
                val profile = result.getOrNull()
                if (profile != null) {
                    currentProfile = profile
                    binding.etProfileName.setText(profile.name)
                    binding.etProfileDescription.setText(profile.description)
                    binding.etProfileLocation.setText(profile.location)
                    binding.etProfileContact.setText(profile.contactNumber)

                    // Checkboxes
                    binding.cbChecklist1.isChecked = profile.cleanlinessChecklist["Fresh Linen & Clean Bedding"] == true
                    binding.cbChecklist2.isChecked = profile.cleanlinessChecklist["Private Attached Tiled Toilet"] == true
                    binding.cbChecklist3.isChecked = profile.cleanlinessChecklist["Hot Water for Bathing (Geyser/Boiler)"] == true
                    binding.cbChecklist4.isChecked = profile.cleanlinessChecklist["Safe Filtered Drinking Water"] == true
                    binding.cbChecklist5.isChecked = profile.cleanlinessChecklist["Daily Room & Toilet Sanitization"] == true

                    // Load photos
                    if (profile.roomPhotoUrl.isNotEmpty()) {
                        localRoomPhotoUrl = profile.roomPhotoUrl
                        binding.ivRoomPhoto.loadUrl(profile.roomPhotoUrl)
                        binding.tvRoomPhotoStatus.text = "Photo loaded"
                    }
                    if (profile.toiletPhotoUrl.isNotEmpty()) {
                        localToiletPhotoUrl = profile.toiletPhotoUrl
                        binding.ivToiletPhoto.loadUrl(profile.toiletPhotoUrl)
                        binding.tvToiletPhotoStatus.text = "Photo loaded"
                    }
                    if (profile.farmPhotoUrl.isNotEmpty()) {
                        localFarmPhotoUrl = profile.farmPhotoUrl
                        binding.ivFarmPhoto.loadUrl(profile.farmPhotoUrl)
                        binding.tvFarmPhotoStatus.text = "Photo loaded"
                    }

                    // Populate Room rate & status for Tab 3
                    binding.etDailyRate.setText(profile.pricePerNight.toString())
                    binding.switchAvailability.isChecked = profile.isAvailable
                    updateRoomAvailabilityPanel(profile.isAvailable)
                }
            }
        }

        // Photo Picker click listeners
        binding.btnUploadRoom.setOnClickListener {
            activePhotoSlot = "ROOM"
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.btnUploadToilet.setOnClickListener {
            activePhotoSlot = "TOILET"
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.btnUploadFarm.setOnClickListener {
            activePhotoSlot = "FARM"
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        // Save Profile button listener
        binding.btnSaveProfile.setOnClickListener {
            val name = binding.etProfileName.text.toString().trim()
            val desc = binding.etProfileDescription.text.toString().trim()
            val location = binding.etProfileLocation.text.toString().trim()
            val phone = binding.etProfileContact.text.toString().trim()

            if (name.isEmpty() || desc.isEmpty() || location.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Please fill out all general profile fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val checklist = mapOf(
                "Fresh Linen & Clean Bedding" to binding.cbChecklist1.isChecked,
                "Private Attached Tiled Toilet" to binding.cbChecklist2.isChecked,
                "Hot Water for Bathing (Geyser/Boiler)" to binding.cbChecklist3.isChecked,
                "Safe Filtered Drinking Water" to binding.cbChecklist4.isChecked,
                "Daily Room & Toilet Sanitization" to binding.cbChecklist5.isChecked
            )

            binding.btnSaveProfile.isEnabled = false
            binding.btnSaveProfile.text = "Saving..."

            lifecycleScope.launch {
                val baseProfile = currentProfile ?: HomestayProfile(id = "hs_${System.currentTimeMillis()}", hostId = hostEmail)
                val updatedProfile = baseProfile.copy(
                    name = name,
                    description = desc,
                    location = location,
                    contactNumber = phone,
                    roomPhotoUrl = localRoomPhotoUrl,
                    toiletPhotoUrl = localToiletPhotoUrl,
                    farmPhotoUrl = localFarmPhotoUrl,
                    cleanlinessChecklist = checklist
                )

                val result = repository.saveProfile(updatedProfile)
                binding.btnSaveProfile.isEnabled = true
                binding.btnSaveProfile.text = "Save Homestay Profile"

                if (result.isSuccess) {
                    currentProfile = updatedProfile
                    Toast.makeText(this@HostMainActivity, "Homestay profile saved successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@HostMainActivity, "Error: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        // ==================== TAB 2: DAILY MENU OPERATIONS ====================
        binding.rvHostMenu.layoutManager = LinearLayoutManager(this)
        menuAdapter = MenuAdapter(emptyList(),
            onAvailabilityChanged = { item, isAvailable ->
                lifecycleScope.launch {
                    repository.updateMenuItemAvailability(item.id, isAvailable)
                }
            },
            onDeleteClicked = { item ->
                lifecycleScope.launch {
                    repository.deleteMenuItem(item.id)
                    loadMenu(repository)
                }
            }
        )
        binding.rvHostMenu.adapter = menuAdapter

        binding.btnAddMenuItem.setOnClickListener {
            val itemName = binding.etMenuItemName.text.toString().trim()
            val isVeg = binding.cbMenuIsVeg.isChecked

            if (itemName.isEmpty()) {
                binding.etMenuItemName.error = "Enter dish name"
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val item = MenuItem(hostId = hostEmail, name = itemName, isVeg = isVeg, isAvailable = true)
                repository.saveMenuItem(item)
                binding.etMenuItemName.setText("")
                loadMenu(repository)
                Toast.makeText(this@HostMainActivity, "$itemName added!", Toast.LENGTH_SHORT).show()
            }
        }

        // ==================== TAB 3: ROOM AVAILABILITY OPERATIONS ====================
        binding.switchAvailability.setOnCheckedChangeListener { _, isChecked ->
            updateRoomAvailabilityPanel(isChecked)
        }

        binding.btnSaveRooms.setOnClickListener {
            val isAvailable = binding.switchAvailability.isChecked
            val priceStr = binding.etDailyRate.text.toString().trim()

            if (priceStr.isEmpty()) {
                binding.etDailyRate.error = "Price is required"
                return@setOnClickListener
            }
            val price = priceStr.toDoubleOrNull() ?: 1000.0

            binding.btnSaveRooms.isEnabled = false
            binding.btnSaveRooms.text = "Updating..."

            lifecycleScope.launch {
                val result = repository.updateRoomStatus(hostEmail, isAvailable, price)
                binding.btnSaveRooms.isEnabled = true
                binding.btnSaveRooms.text = "Update Availability & Pricing"

                if (result.isSuccess) {
                    currentProfile = currentProfile?.copy(isAvailable = isAvailable, pricePerNight = price)
                    Toast.makeText(this@HostMainActivity, "Rooms status and rate updated!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@HostMainActivity, "Error: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        // ==================== TAB 4: LOCAL GUIDE ATTRACTS ====================
        binding.rvHostGuide.layoutManager = LinearLayoutManager(this)
        guideAdapter = GuideAdapter(emptyList())
        binding.rvHostGuide.adapter = guideAdapter

        binding.btnAddSpot.setOnClickListener {
            val title = binding.etSpotTitle.text.toString().trim()
            val desc = binding.etSpotDescription.text.toString().trim()

            if (title.isEmpty() || desc.isEmpty()) {
                Toast.makeText(this, "Fill out attraction title and description!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val spot = TouristSpot(hostId = hostEmail, title = title, description = desc)
                repository.saveTouristSpot(spot)
                binding.etSpotTitle.setText("")
                binding.etSpotDescription.setText("")
                loadGuideSpots(repository)
                Toast.makeText(this@HostMainActivity, "$title added to local guide!", Toast.LENGTH_SHORT).show()
            }
        }

        // ==================== TAB 5: TRAVELER INQUIRIES ====================
        binding.rvHostInquiries.layoutManager = LinearLayoutManager(this)
        inquiryAdapter = InquiryAdapter(emptyList(),
            onCallClicked = { inquiry ->
                // Call traveler: Fire Dialer Intent
                lifecycleScope.launch {
                    repository.updateInquiryStatus(inquiry.id, "CALLED")
                    loadInquiries(repository)
                }
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${inquiry.travelerPhone}"))
                startActivity(intent)
            }
        )
        binding.rvHostInquiries.adapter = inquiryAdapter

        // Logout Action
        binding.ivLogout.setOnClickListener {
            repository.logoutUser()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        }
    }

    private fun hideAllPages() {
        binding.layoutProfilePage.visibility = View.GONE
        binding.layoutMenuPage.visibility = View.GONE
        binding.layoutRoomsPage.visibility = View.GONE
        binding.layoutGuidePage.visibility = View.GONE
        binding.layoutInquiriesPage.visibility = View.GONE
    }

    private fun loadMenu(repository: com.namma.homestay.data.repository.HomestayRepository) {
        lifecycleScope.launch {
            val result = repository.getMenu(hostEmail)
            if (result.isSuccess) {
                menuAdapter.updateList(result.getOrDefault(emptyList()))
            }
        }
    }

    private fun loadGuideSpots(repository: com.namma.homestay.data.repository.HomestayRepository) {
        lifecycleScope.launch {
            val result = repository.getTouristSpots(hostEmail)
            if (result.isSuccess) {
                guideAdapter.updateList(result.getOrDefault(emptyList()))
            }
        }
    }

    private fun loadInquiries(repository: com.namma.homestay.data.repository.HomestayRepository) {
        lifecycleScope.launch {
            val result = repository.getInquiriesForHost(hostEmail)
            if (result.isSuccess) {
                inquiryAdapter.updateList(result.getOrDefault(emptyList()))
            }
        }
    }

    private fun updateRoomAvailabilityPanel(isAvailable: Boolean) {
        if (isAvailable) {
            binding.tvStatusText.text = "ROOMS AVAILABLE TODAY"
            binding.tvStatusText.setTextColor(resources.getColor(R.color.green, theme))
            binding.panelStatusColor.setBackgroundColor(resources.getColor(R.color.primary_light, theme))
        } else {
            binding.tvStatusText.text = "FULLY BOOKED TODAY"
            binding.tvStatusText.setTextColor(resources.getColor(R.color.red, theme))
            binding.panelStatusColor.setBackgroundColor(resources.getColor(R.color.secondary_light, theme))
        }
    }

    // Custom Zero-Dependency Background Image Loader using Kotlin Coroutines
    private fun ImageView.loadUrl(url: String) {
        if (url.isEmpty()) return
        if (url.startsWith("http")) {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val stream = URL(url).openStream()
                    val bitmap = BitmapFactory.decodeStream(stream)
                    withContext(Dispatchers.Main) {
                        setImageBitmap(bitmap)
                    }
                } catch (e: Exception) {
                    // Suppress and show default gallery icon
                }
            }
        } else {
            try {
                setImageURI(Uri.parse(url))
            } catch (e: Exception) {
                // Fallback to default
            }
        }
    }
}
