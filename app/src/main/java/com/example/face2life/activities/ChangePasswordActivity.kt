package com.example.face2life.activities

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R
import com.example.face2life.network.ApiClient
import com.example.face2life.network.ApiResponse
import com.example.face2life.utils.SessionManager
import com.google.android.material.snackbar.Snackbar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var etOldPassword: EditText
    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnUpdatePassword: Button
    private lateinit var tvForgotPassword: TextView

    // Password rule views
    private lateinit var ruleLength: TextView
    private lateinit var ruleUpper: TextView
    private lateinit var ruleLower: TextView
    private lateinit var ruleNumber: TextView
    private lateinit var ruleSpecial: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        btnBack = findViewById(R.id.btnBack)
        etOldPassword = findViewById(R.id.etOldPassword)
        etNewPassword = findViewById(R.id.etNewPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnUpdatePassword = findViewById(R.id.btnUpdatePassword)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)

        ruleLength = findViewById(R.id.ruleLength)
        ruleUpper = findViewById(R.id.ruleUpper)
        ruleLower = findViewById(R.id.ruleLower)
        ruleNumber = findViewById(R.id.ruleNumber)
        ruleSpecial = findViewById(R.id.ruleSpecial)

        // Disable new password fields initially
        etNewPassword.isEnabled = false
        etConfirmPassword.isEnabled = false

        btnBack.setOnClickListener { finish() }

        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        // Enable new password fields after old password entered
        etOldPassword.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val enabled = s.toString().trim().isNotEmpty()
                etNewPassword.isEnabled = enabled
                etConfirmPassword.isEnabled = enabled
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Live password rule validation
        etNewPassword.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val pwd = s.toString()

                updateRule(ruleLength, pwd.length >= 8)
                updateRule(ruleUpper, pwd.any { it.isUpperCase() })
                updateRule(ruleLower, pwd.any { it.isLowerCase() })
                updateRule(ruleNumber, pwd.any { it.isDigit() })
                updateRule(ruleSpecial, pwd.any { !it.isLetterOrDigit() })
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnUpdatePassword.setOnClickListener {
            changePassword()
        }
    }

    private fun updateRule(textView: TextView, isValid: Boolean) {
        textView.setTextColor(
            if (isValid) Color.parseColor("#2E7D32") else Color.parseColor("#888888")
        )
    }

    private fun changePassword() {

        val oldPassword = etOldPassword.text.toString().trim()
        val newPassword = etNewPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        if (oldPassword.isEmpty()) {
            etOldPassword.error = "Enter old password"
            return
        }

        if (!isValidPassword(newPassword)) {
            etNewPassword.error = "Password does not meet requirements"
            return
        }

        if (newPassword != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            return
        }

        btnUpdatePassword.isEnabled = false

        ApiClient.apiService.changePassword(
            userId = SessionManager.userId,
            oldPassword = oldPassword,
            newPassword = newPassword
        ).enqueue(object : Callback<ApiResponse> {

            override fun onResponse(
                call: Call<ApiResponse>,
                response: Response<ApiResponse>
            ) {
                btnUpdatePassword.isEnabled = true

                if (response.isSuccessful && response.body() != null) {

                    val apiResponse = response.body()!!
                    val message = apiResponse.message.lowercase()

                    // ✅ SUCCESS
                    if (message.contains("success") || message.contains("updated")) {
                        showTopMessage("Password updated successfully")
                        finish()
                        return
                    }

                    // ❌ OLD PASSWORD WRONG
                    if (message.contains("old password")) {
                        etOldPassword.error = "Old password is incorrect"
                        etOldPassword.requestFocus()
                        return
                    }

                    showTopMessage(apiResponse.message)

                } else {
                    showTopMessage("Server error. Try again.")
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                btnUpdatePassword.isEnabled = true
                showTopMessage("Network error. Please try again.")
            }
        })
    }

    // 🔔 TOP POPUP MESSAGE
    private fun showTopMessage(message: String) {
        val snackbar = Snackbar.make(
            findViewById(android.R.id.content),
            message,
            Snackbar.LENGTH_SHORT
        )

        val view = snackbar.view
        val params = view.layoutParams as FrameLayout.LayoutParams
        params.gravity = Gravity.TOP
        params.topMargin = 80
        view.layoutParams = params

        snackbar.show()
    }

    private fun isValidPassword(password: String): Boolean {
        return Regex(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$"
        ).matches(password)
    }
}
