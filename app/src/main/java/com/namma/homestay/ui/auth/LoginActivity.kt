package com.namma.homestay.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.namma.homestay.R
import com.namma.homestay.data.repository.RepositoryProvider
import com.namma.homestay.databinding.ActivityLoginBinding
import com.namma.homestay.ui.host.HostMainActivity
import com.namma.homestay.ui.traveler.TravelerMainActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repository = RepositoryProvider.getRepository(this)

        // Check if user is already logged in (Auto-Login check)
        lifecycleScope.launch {
            val currentSession = repository.getCurrentUserSession()
            if (currentSession != null) {
                navigateToDashboard(currentSession.role, currentSession.email)
            }
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val isHostSelected = binding.rbHost.isChecked

            if (email.isEmpty()) {
                binding.etEmail.error = "Email is required"
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                binding.etPassword.error = "Password is required"
                return@setOnClickListener
            }

            // Show loading indicators
            binding.btnLogin.isEnabled = false
            binding.btnLogin.text = "Logging in..."

            lifecycleScope.launch {
                val expectedRole = if (isHostSelected) "HOST" else "TRAVELER"
                val result = repository.loginUser(email, password)
                
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Login"

                if (result.isSuccess) {
                    val session = result.getOrThrow()
                    // Check if role is aligned, or just log in with their correct registered role
                    navigateToDashboard(session.role, session.email)
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "Login failed"
                    Toast.makeText(this@LoginActivity, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
        }

        binding.tvGoToSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    private fun navigateToDashboard(role: String, email: String) {
        val intent = if (role == "HOST") {
            Intent(this, HostMainActivity::class.java)
        } else {
            Intent(this, TravelerMainActivity::class.java)
        }
        intent.putExtra("USER_EMAIL", email)
        startActivity(intent)
        finish()
    }
}
