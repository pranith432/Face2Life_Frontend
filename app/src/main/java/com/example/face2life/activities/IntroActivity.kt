package com.example.face2life.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R
import androidx.core.content.edit

class IntroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro)

        val btnGetStarted = findViewById<Button>(R.id.btnGetStarted)

        btnGetStarted.setOnClickListener {

            // ✅ VERY IMPORTANT: Mark intro as completed
            getSharedPreferences("face2life", MODE_PRIVATE)
                .edit {
                    putBoolean("first_launch", false)
                }

            // 👉 Continue to next intro screen
            startActivity(
                Intent(this@IntroActivity, WhyFaceActivity::class.java)
            )
            finish()
        }
    }
}
