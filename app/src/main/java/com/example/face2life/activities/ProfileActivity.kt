package com.example.face2life.activities

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.face2life.R
import com.example.face2life.network.ApiClient
import org.w3c.dom.Text

class ProfileActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences

    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView
    private lateinit var imgProfile: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        prefs = getSharedPreferences("face2life", MODE_PRIVATE)

        // 🔗 Views
        tvUserName = findViewById(R.id.tvUserName)
        tvUserEmail = findViewById(R.id.tvUserEmail)
        imgProfile = findViewById(R.id.imgProfileTop)

        val cardEditProfile: LinearLayout = findViewById(R.id.cardEditProfile)
        val cardPrivacy: LinearLayout = findViewById(R.id.cardPrivacy)
        val cardHelp: LinearLayout = findViewById(R.id.cardHelp)
        val cardLogout: LinearLayout = findViewById(R.id.cardLogout)

        // 🔹 Edit Profile
        cardEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        // 🔹 Privacy
        cardPrivacy.setOnClickListener {
            startActivity(Intent(this, PrivacySecurityActivity::class.java))
        }

        // 🔹 Help
        cardHelp.setOnClickListener {
            startActivity(Intent(this, HelpActivity::class.java))
        }

        // 🔹 Logout
        cardLogout.setOnClickListener {
            prefs.edit().clear().apply()

            startActivity(
                Intent(this, LoginActivity::class.java)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        }

        // 🔹 Back
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

    }

    // 🔥 THIS IS THE MOST IMPORTANT PART
    override fun onResume() {
        super.onResume()
        loadProfileData()
    }

    private fun loadProfileData() {

        val username = prefs.getString("username", "User")
        val email = prefs.getString("email", "")
        val profileImage = prefs.getString("profile_image", null)

        tvUserName.text = username
        tvUserEmail.text = email

        if (profileImage != null) {
            Glide.with(this)
                .load(ApiClient.IMAGE_BASE_URL + profileImage.replace("uploads/", ""))
                .circleCrop()
                .placeholder(R.drawable.profile_placeholder)
                .into(imgProfile)
        } else {
            imgProfile.setImageResource(R.drawable.profile_placeholder)
        }
    }
}
