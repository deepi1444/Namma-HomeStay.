package com.namma.homestay.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.namma.homestay.data.repository.RepositoryProvider
import com.namma.homestay.databinding.ActivitySignupBinding
import com.namma.homestay.ui.host.HostMainActivity
import com.namma.homestay.ui.traveler.TravelerMainActivity
import kotlinx.coroutines.launch

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repository = RepositoryProvider.getRepository(this)

        binding.btnSignup.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()
            val isHost = binding.rbHost.isChecked

            if (email.isEmpty()) {
                binding.etEmail.error = "Email is required"
                return@setOnClickListener
            }
            if (password.length < 6) {
                binding.etPassword.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }
            if (password != confirmPassword) {
                binding.etConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }

            // Disable button during signup
            binding.btnSignup.isEnabled = false
            binding.btnSignup.text = "Creating account..."

            lifecycleScope.launch {
                val role = if (isHost) "HOST" else "TRAVELER"
                val result = repository.signupUser(email, password, role)

                binding.btnSignup.isEnabled = true
                binding.btnSignup.text = "Sign Up"

                if (result.isSuccess) {
                    Toast.makeText(this@SignupActivity, "Account created successfully!", Toast.LENGTH_SHORT).show()
                    navigateToDashboard(role, email)
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "Signup failed"
                    Toast.makeText(this@SignupActivity, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
        }

        binding.tvGoToLogin.setOnClickListener {
            finish()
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
        finishAffinity() // Clear backstack so they don't back into login
    }
}
