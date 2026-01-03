package com.example.face2life.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R

class PermissionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permission)

        val btnAllow = findViewById<Button>(R.id.btnAllow)
        val tvLater = findViewById<TextView>(R.id.tvLater)

        // ✅ Allow Access button
        btnAllow.setOnClickListener {
            completeOnboarding()
        }

        // ✅ Maybe Later / Skip button
        tvLater.setOnClickListener {
            completeOnboarding()
        }
    }

    // 🔥 VERY IMPORTANT: Mark onboarding as completed
    private fun completeOnboarding() {
        getSharedPreferences("face2life", MODE_PRIVATE)
            .edit()
            .putBoolean("onboarding_completed", true)
            .apply()

        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
