package com.example.face2life.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R

class PrivacyActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy)

        val btnAgree = findViewById<Button>(R.id.btnAgree)

        btnAgree.setOnClickListener {
            startActivity(Intent(this, PermissionActivity::class.java))
        }
    }
}
