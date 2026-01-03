package com.example.face2life.activities

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R
import com.example.face2life.network.ApiClient
import com.example.face2life.network.ApiResponse
import com.example.face2life.network.ApiService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var btnSendOtp: Button
    private lateinit var tvBackLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        etEmail = findViewById(R.id.etEmail)
        btnSendOtp = findViewById(R.id.btnSendOtp)
        tvBackLogin = findViewById(R.id.tvBackLogin)

        btnSendOtp.setOnClickListener {
            sendOtp()
        }

        tvBackLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun sendOtp() {

        val email = etEmail.text.toString().trim()

        // ---------- VALIDATION ----------
        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            etEmail.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter valid email address"
            etEmail.requestFocus()
            return
        }

        // 🔒 Disable button to avoid double tap
        btnSendOtp.isEnabled = false

        // 🚀 OPEN OTP SCREEN IMMEDIATELY (NO WAIT)
        startActivity(
            Intent(this, OtpActivity::class.java)
                .putExtra("email", email)
                .putExtra("flow", OtpActivity.FLOW_FORGOT)
        )

        // ---------- API CALL IN BACKGROUND ----------
        val requestBody = mapOf("email" to email)

        val apiService = ApiClient.retrofit.create(ApiService::class.java)
        apiService.forgotPassword(requestBody)
            .enqueue(object : Callback<ApiResponse> {

                override fun onResponse(
                    call: Call<ApiResponse>,
                    response: Response<ApiResponse>
                ) {
                    btnSendOtp.isEnabled = true
                    // No UI blocking here
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    btnSendOtp.isEnabled = true
                    runOnUiThread {
                        Toast.makeText(
                            this@ForgotPasswordActivity,
                            "Network error. Please try again.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            })
    }
}
