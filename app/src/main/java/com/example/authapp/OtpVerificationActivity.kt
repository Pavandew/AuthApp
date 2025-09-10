package com.example.authapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.*
import java.util.Locale

class OtpVerificationActivity : AppCompatActivity() {

    private lateinit var tvEmail: TextView
    private lateinit var etOtp: EditText
    private lateinit var btnVerifyOtp: Button
    private lateinit var tvResendOtp: TextView
    private lateinit var progressBar: ProgressBar

    private var correctOtp: String? = null
    private var email: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp_verification)

        // Initialize views
        tvEmail = findViewById(R.id.tvEmail)
        etOtp = findViewById(R.id.etOtp)
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp)
        tvResendOtp = findViewById(R.id.tvResendOtp)
        progressBar = findViewById(R.id.progressBar)

        correctOtp = intent.getStringExtra("OTP")
        email = intent.getStringExtra("EMAIL")

        tvEmail.text = "We've sent an OTP to $email"

        setupClickListeners()
    }

    private fun setupClickListeners() {
        btnVerifyOtp.setOnClickListener {
            val enteredOtp = etOtp.text.toString().trim()
            if (enteredOtp.isEmpty() || enteredOtp.length != 6) {
                etOtp.error = "Please enter valid 6-digit OTP"
                return@setOnClickListener
            }
            verifyOTP(enteredOtp)
        }

        tvResendOtp.setOnClickListener {
            resendOTP()
        }
    }

    private fun verifyOTP(enteredOtp: String) {
        progressBar.visibility = android.view.View.VISIBLE
        btnVerifyOtp.isEnabled = false

        CoroutineScope(Dispatchers.Main).launch {
            delay(1500)

            progressBar.visibility = android.view.View.GONE
            btnVerifyOtp.isEnabled = true

            if (enteredOtp == correctOtp) {
                Toast.makeText(this@OtpVerificationActivity, "Login successful!", Toast.LENGTH_SHORT).show()
                navigateToDashboard()
            } else {
                Toast.makeText(this@OtpVerificationActivity, "Invalid OTP. Please try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun resendOTP() {
        progressBar.visibility = android.view.View.VISIBLE
        tvResendOtp.isEnabled = false

        // Generate a new OTP
        correctOtp = String.format(Locale.getDefault(), "%06d", kotlin.random.Random.nextInt(0, 999999))

        CoroutineScope(Dispatchers.Main).launch {
            delay(2000)

            progressBar.visibility = android.view.View.GONE
            tvResendOtp.isEnabled = true

            Toast.makeText(
                this@OtpVerificationActivity,
                "New OTP sent: $correctOtp",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun navigateToDashboard() {
        val intent = Intent(this, DashboardActivity::class.java).apply {
            putExtra("EMAIL", email)
        }
        startActivity(intent)
        finishAffinity()
    }
}