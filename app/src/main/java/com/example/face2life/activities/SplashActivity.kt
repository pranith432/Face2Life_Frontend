package com.example.face2life.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R

class
SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({

            val prefs = getSharedPreferences("face2life", MODE_PRIVATE)

            val isFirstLaunch = prefs.getBoolean("first_launch", true)
            val isLoggedIn = prefs.getBoolean("logged_in", false)

            val intent = when {
                isFirstLaunch -> {
                    Intent(this, IntroActivity::class.java)
                }
                isLoggedIn -> {
                    Intent(this, HomeActivity::class.java)
                }
                else -> {
                    Intent(this, LoginActivity::class.java)
                }
            }

            startActivity(intent)
            finish()

        }, 2000)
    }
}
