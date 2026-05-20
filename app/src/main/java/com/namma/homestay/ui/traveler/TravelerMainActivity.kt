package com.namma.homestay.ui.traveler

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.namma.homestay.data.repository.RepositoryProvider
import com.namma.homestay.databinding.ActivityTravelerMainBinding
import com.namma.homestay.ui.auth.LoginActivity
import kotlinx.coroutines.launch

class TravelerMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTravelerMainBinding
    private lateinit var adapter: HomestayAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTravelerMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repository = RepositoryProvider.getRepository(this)

        // Recycler Setup
        binding.rvTravelerHomestays.layoutManager = LinearLayoutManager(this)
        adapter = HomestayAdapter(emptyList(), lifecycleScope) { profile ->
            // Launch Details Activity
            val intent = Intent(this, HomestayDetailActivity::class.java).apply {
                putExtra("HOMESTAY_ID", profile.id)
                putExtra("HOST_ID", profile.hostId)
            }
            startActivity(intent)
        }
        binding.rvTravelerHomestays.adapter = adapter

        // Fetch Homestays from repository
        loadHomestays(repository)

        // Live instant search text watcher
        binding.etSearchQuery.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Logout
        binding.ivTravelerLogout.setOnClickListener {
            repository.logoutUser()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadHomestays(repository: com.namma.homestay.data.repository.HomestayRepository) {
        lifecycleScope.launch {
            val result = repository.getAllHomestays()
            if (result.isSuccess) {
                val list = result.getOrDefault(emptyList())
                if (list.isEmpty()) {
                    binding.rvTravelerHomestays.visibility = View.GONE
                    binding.layoutEmptyState.visibility = View.VISIBLE
                } else {
                    binding.rvTravelerHomestays.visibility = View.VISIBLE
                    binding.layoutEmptyState.visibility = View.GONE
                    adapter.updateList(list)
                }
            } else {
                Toast.makeText(this@TravelerMainActivity, "Failed to load homestays: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
