package com.example.face2life.activities

import android.content.Intent
import android.content.SharedPreferences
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

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvSignup: TextView
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences("face2life", MODE_PRIVATE)

        // ✅ AUTO LOGIN
        if (prefs.getBoolean("is_logged_in", false)) {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        // Initialize views
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvSignup = findViewById(R.id.tvSignup)

        // Login
        btnLogin.setOnClickListener {
            handleLogin()
        }

        // Forgot password
        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        // Signup
        tvSignup.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun handleLogin() {

        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // Validation
        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            etEmail.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter valid email"
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Password is required"
            etPassword.requestFocus()
            return
        }

        val requestBody = mapOf(
            "email" to email,
            "password" to password
        )

        val apiService = ApiClient.retrofit.create(ApiService::class.java)

        btnLogin.isEnabled = false

        apiService.login(requestBody).enqueue(object : Callback<ApiResponse> {

            override fun onResponse(
                call: Call<ApiResponse>,
                response: Response<ApiResponse>
            ) {
                btnLogin.isEnabled = true

                if (response.isSuccessful && response.body() != null) {

                    val apiResponse = response.body()!!

                    Toast.makeText(
                        this@LoginActivity,
                        apiResponse.message,
                        Toast.LENGTH_SHORT
                    ).show()

                    if (apiResponse.status == "success") {

                        // ✅ SAVE SESSION
                        prefs.edit()
                            .putBoolean("is_logged_in", true)
                            .putString("email", email)
                            .putString(
                                "username",
                                apiResponse.username ?: "User"
                            )
                            .apply()

                        // ✅ GO TO HOME (CLEAR BACK STACK)
                        val intent = Intent(this@LoginActivity, HomeActivity::class.java)
                        intent.flags =
                            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }

                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        "Login failed. Try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                btnLogin.isEnabled = true
                Toast.makeText(
                    this@LoginActivity,
                    "Network error. Please try again.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}