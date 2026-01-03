package com.example.face2life.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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

class OtpActivity : AppCompatActivity() {

    companion object {
        const val FLOW_REGISTER = "register"
        const val FLOW_FORGOT = "forgot"
    }

    private lateinit var otp1: EditText
    private lateinit var otp2: EditText
    private lateinit var otp3: EditText
    private lateinit var otp4: EditText
    private lateinit var otp5: EditText
    private lateinit var otp6: EditText
    private lateinit var btnVerify: Button
    private lateinit var tvResend: TextView

    private lateinit var email: String
    private lateinit var flow: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp)

        // Get data from previous screen
        email = intent.getStringExtra("email") ?: ""
        flow = intent.getStringExtra("flow") ?: FLOW_REGISTER

        // Initialize views
        otp1 = findViewById(R.id.otp1)
        otp2 = findViewById(R.id.otp2)
        otp3 = findViewById(R.id.otp3)
        otp4 = findViewById(R.id.otp4)
        otp5 = findViewById(R.id.otp5)
        otp6 = findViewById(R.id.otp6)
        btnVerify = findViewById(R.id.btnVerify)
        tvResend = findViewById(R.id.tvResend)

        setupOtpInputs()

        btnVerify.setOnClickListener {
            verifyOtp()
        }

        tvResend.setOnClickListener {
            resendOtp()
        }
    }

    // ---------- OTP INPUT HANDLING ----------
    private fun setupOtpInputs() {
        moveNext(otp1, otp2)
        moveNext(otp2, otp3)
        moveNext(otp3, otp4)
        moveNext(otp4, otp5)
        moveNext(otp5, otp6)
    }

    private fun moveNext(current: EditText, next: EditText) {
        current.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s?.length == 1) {
                    next.requestFocus()
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    // ---------- VERIFY OTP ----------
    private fun verifyOtp() {

        val otp = otp1.text.toString() +
                otp2.text.toString() +
                otp3.text.toString() +
                otp4.text.toString() +
                otp5.text.toString() +
                otp6.text.toString()

        if (otp.length != 6) {
            Toast.makeText(this, "Enter complete OTP", Toast.LENGTH_SHORT).show()
            return
        }

        val requestBody = mapOf(
            "email" to email,
            "otp" to otp
        )

        btnVerify.isEnabled = false

        val apiService = ApiClient.retrofit.create(ApiService::class.java)
        apiService.verifyOtp(requestBody)
            .enqueue(object : Callback<ApiResponse> {

                override fun onResponse(
                    call: Call<ApiResponse>,
                    response: Response<ApiResponse>
                ) {
                    btnVerify.isEnabled = true

                    if (response.isSuccessful && response.body() != null) {

                        val apiResponse = response.body()!!
                        Toast.makeText(
                            this@OtpActivity,
                            apiResponse.message,
                            Toast.LENGTH_SHORT
                        ).show()

                        if (apiResponse.status == "success") {

                            if (flow == FLOW_REGISTER) {
                                // ✅ Registration flow → go to Login
                                Toast.makeText(
                                    this@OtpActivity,
                                    "Account created successfully. Please login.",
                                    Toast.LENGTH_LONG
                                ).show()

                                val intent = Intent(
                                    this@OtpActivity,
                                    LoginActivity::class.java
                                )
                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)

                            } else if (flow == FLOW_FORGOT) {
                                // 🔐 Forgot password flow → reset password
                                val intent = Intent(
                                    this@OtpActivity,
                                    ResetPasswordActivity::class.java
                                )
                                intent.putExtra("email", email)
                                startActivity(intent)
                                finish()
                            }
                        }

                    } else {
                        Toast.makeText(
                            this@OtpActivity,
                            "OTP verification failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    btnVerify.isEnabled = true
                    Toast.makeText(
                        this@OtpActivity,
                        "Network error. Try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    // ---------- RESEND OTP ----------
    private fun resendOtp() {

        val requestBody = mapOf(
            "email" to email
        )

        val apiService = ApiClient.retrofit.create(ApiService::class.java)
        apiService.resendOtp(requestBody)
            .enqueue(object : Callback<ApiResponse> {

                override fun onResponse(
                    call: Call<ApiResponse>,
                    response: Response<ApiResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        Toast.makeText(
                            this@OtpActivity,
                            response.body()!!.message,
                            Toast.LENGTH_SHORT
                        ).show()
                        clearOtpBoxes()
                    }
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    Toast.makeText(
                        this@OtpActivity,
                        "Network error. Try again.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun clearOtpBoxes() {
        otp1.text.clear()
        otp2.text.clear()
        otp3.text.clear()
        otp4.text.clear()
        otp5.text.clear()
        otp6.text.clear()
        otp1.requestFocus()
    }
}
