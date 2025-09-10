package com.example.authapp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import kotlinx.coroutines.*
import java.util.*
import kotlin.random.Random

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var btnSendOtp: Button
    private lateinit var progressBar: ProgressBar

    private var storedOtp: String? = null
    private var storedEmail: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize views
        etEmail = findViewById(R.id.etEmail)
        btnSendOtp = findViewById(R.id.btnSendOtp)
        progressBar = findViewById(R.id.progressBar)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        btnSendOtp.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (validateEmail(email)) {
                sendOTP(email)
            }
        }
    }

    private fun validateEmail(email: String): Boolean {
        return if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Please enter a valid email address"
            false
        } else {
            true
        }
    }

    private fun sendOTP(email: String) {
        progressBar.visibility = android.view.View.VISIBLE
        btnSendOtp.isEnabled = false

        // Generate a random 6-digit OTP
        val otp = String.format(Locale.getDefault(), "%06d", Random.nextInt(0, 999999))
        storedOtp = otp
        storedEmail = email

        // Simulate network delay
        CoroutineScope(Dispatchers.Main).launch {
            delay(2000)

            progressBar.visibility = android.view.View.GONE
            btnSendOtp.isEnabled = true

            Toast.makeText(
                this@LoginActivity,
                "OTP sent to your email: $otp",
                Toast.LENGTH_LONG
            ).show()

            navigateToOTPVerification(email)
        }
    }

    private fun navigateToOTPVerification(email: String) {
        val intent = Intent(this, OtpVerificationActivity::class.java).apply {
            putExtra("EMAIL", email)
            putExtra("OTP", storedOtp)
        }
        startActivity(intent)
    }
}