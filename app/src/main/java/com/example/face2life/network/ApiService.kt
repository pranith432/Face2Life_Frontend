package com.example.face2life.network

import com.example.face2life.model.AnalyzeResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    /* =========================
       AUTH – LOGIN
       ========================= */
    @POST("register.php")
    fun register(
        @Body data: Map<String, String>
    ): Call<ApiResponse>

    /* ================= LOGIN ================= */
    @POST("login.php")
    fun login(
        @Body data: Map<String, String>
    ): Call<ApiResponse>

    /* ================= SEND OTP ================= */
    @POST("send_otp.php")
    fun sendOtp(
        @Body data: Map<String, String>
    ): Call<ApiResponse>
    @POST("resend_otp.php")
    fun resendOtp(
        @Body data: Map<String, String>
    ): Call<ApiResponse>

    /* ================= VERIFY OTP ================= */
    @POST("verify_otp.php")
    fun verifyOtp(
        @Body data: Map<String, String>
    ): Call<ApiResponse>

    /* ================= FORGOT PASSWORD ================= */
    @POST("forgot_password.php")
    fun forgotPassword(
        @Body data: Map<String, String>
    ): Call<ApiResponse>

    /* =========================
       AUTH – RESET PASSWORD
       ========================= */
    @POST("reset_password.php")
    fun resetPassword(
        @Body data: Map<String, String>
    ): Call<ApiResponse>

    @FormUrlEncoded
    @POST("change_password.php")
    fun changePassword(
        @Query("user_id") userId: String,
        @Query("old_password") oldPassword: String,
        @Query("new_password") newPassword: String
    ): Call<ApiResponse>


    /* =========================
       PROFILE IMAGE UPLOAD
       ========================= */
    @Multipart
    @POST("upload_profile.php")
    fun uploadProfileImage(
        @Part image: MultipartBody.Part,
        @Part("user_id") userId: RequestBody
    ): Call<Map<String, String>>

    /* =========================
       GEMINI FACE ANALYSIS
       ========================= */
    @Multipart
    @POST("analyze.php")
    fun analyzeFace(
        @Part image: MultipartBody.Part
    ): Call<AnalyzeResponse>
}
