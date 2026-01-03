package com.example.face2life.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import com.example.face2life.R
import com.example.face2life.network.ApiClient
import com.example.face2life.network.ApiResponse
import com.example.face2life.network.ApiService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnCreateAccount: Button

    private lateinit var tvLen: TextView
    private lateinit var tvUpper: TextView
    private lateinit var tvLower: TextView
    private lateinit var tvDigit: TextView
    private lateinit var tvSpecial: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnCreateAccount = findViewById(R.id.btnCreateAccount)

        tvLen = findViewById(R.id.tvLen)
        tvUpper = findViewById(R.id.tvUpper)
        tvLower = findViewById(R.id.tvLower)
        tvDigit = findViewById(R.id.tvDigit)
        tvSpecial = findViewById(R.id.tvSpecial)

        etPassword.addTextChangedListener(passwordWatcher)

        btnCreateAccount.setOnClickListener {
            handleRegister()
        }
    }

    // 🔐 Live password checker
    private val passwordWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun afterTextChanged(s: Editable?) {}

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            val p = s.toString()
            updateRule(tvLen, p.length >= 8)
            updateRule(tvUpper, p.matches(Regex(".*[A-Z].*")))
            updateRule(tvLower, p.matches(Regex(".*[a-z].*")))
            updateRule(tvDigit, p.matches(Regex(".*\\d.*")))
            updateRule(tvSpecial, p.matches(Regex(".*[@#$%&!].*")))
        }
    }

    private fun updateRule(tv: TextView, ok: Boolean) {
        tv.setTextColor(if (ok) "#2E7D32".toColorInt() else "#777777".toColorInt())
    }

    private fun handleRegister() {

        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()

        if (fullName.isEmpty() || !fullName.matches(Regex("^[A-Za-z ]+$"))) {
            etFullName.error = "Enter valid full name"
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Enter valid email"
            return
        }

        val passwordRegex =
            Regex("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#$%&!]).{8,}$")

        if (!passwordRegex.matches(password)) {
            Toast.makeText(this, "Password does not meet requirements", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            return
        }

        // 🔥 DISABLE BUTTON
        btnCreateAccount.isEnabled = false

        // 🚀 OPEN OTP SCREEN IMMEDIATELY
        startActivity(
            Intent(this, OtpActivity::class.java)
                .putExtra("email", email)
                .putExtra("flow", OtpActivity.FLOW_REGISTER)
        )

        // 🌐 API CALL RUNS IN BACKGROUND
        val requestBody = mapOf(
            "full_name" to fullName,
            "email" to email,
            "password" to password
        )

        val apiService = ApiClient.retrofit.create(ApiService::class.java)
        apiService.register(requestBody)
            .enqueue(object : Callback<ApiResponse> {

                override fun onResponse(
                    call: Call<ApiResponse>,
                    response: Response<ApiResponse>
                ) {
                    btnCreateAccount.isEnabled = true
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    btnCreateAccount.isEnabled = true
                    runOnUiThread {
                        Toast.makeText(
                            this@RegisterActivity,
                            "Network error",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            })
    }
}
