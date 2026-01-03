package com.example.face2life.activities

import android.content.Intent
import android.os.Bundle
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

class ResetPasswordActivity : AppCompatActivity() {

    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnReset: Button

    // Password rule TextViews (for future UI highlighting if needed)
    private lateinit var tvLen: TextView
    private lateinit var tvUpper: TextView
    private lateinit var tvLower: TextView
    private lateinit var tvDigit: TextView
    private lateinit var tvSpecial: TextView

    private lateinit var email: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        // Get email from OTP screen
        email = intent.getStringExtra("email") ?: ""

        // Initialize views (EXACT IDs from XML)
        etNewPassword = findViewById(R.id.etNewPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnReset = findViewById(R.id.btnReset)

        tvLen = findViewById(R.id.tvLen)
        tvUpper = findViewById(R.id.tvUpper)
        tvLower = findViewById(R.id.tvLower)
        tvDigit = findViewById(R.id.tvDigit)
        tvSpecial = findViewById(R.id.tvSpecial)

        btnReset.setOnClickListener {
            resetPassword()
        }
    }

    private fun resetPassword() {

        val newPassword = etNewPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        // ---------- VALIDATIONS ----------

        if (newPassword.isEmpty()) {
            etNewPassword.error = "Password is required"
            etNewPassword.requestFocus()
            return
        }

        // Password rules (same as backend)
        val passwordRegex =
            Regex("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#\$%&!]).{8,}$")

        if (!passwordRegex.matches(newPassword)) {
            Toast.makeText(
                this,
                "Password does not meet the required rules",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (confirmPassword.isEmpty()) {
            etConfirmPassword.error = "Confirm your password"
            etConfirmPassword.requestFocus()
            return
        }

        if (newPassword != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            etConfirmPassword.requestFocus()
            return
        }

        btnReset.isEnabled = false

        // ---------- API CALL ----------

        val requestBody = mapOf(
            "email" to email,
            "new_password" to newPassword
        )

        val apiService = ApiClient.retrofit.create(ApiService::class.java)
        apiService.resetPassword(requestBody)
            .enqueue(object : Callback<ApiResponse> {

                override fun onResponse(
                    call: Call<ApiResponse>,
                    response: Response<ApiResponse>
                ) {
                    btnReset.isEnabled = true

                    if (response.isSuccessful && response.body() != null) {

                        val apiResponse = response.body()!!
                        Toast.makeText(
                            this@ResetPasswordActivity,
                            apiResponse.message,
                            Toast.LENGTH_SHORT
                        ).show()

                        if (apiResponse.status == "success") {
                            // Redirect to Login page
                            val intent = Intent(
                                this@ResetPasswordActivity,
                                LoginActivity::class.java
                            )
                            intent.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            finish()
                        }

                    } else {
                        Toast.makeText(
                            this@ResetPasswordActivity,
                            "Password reset failed. Try again.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    btnReset.isEnabled = true
                    Toast.makeText(
                        this@ResetPasswordActivity,
                        "Network error. Please try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
