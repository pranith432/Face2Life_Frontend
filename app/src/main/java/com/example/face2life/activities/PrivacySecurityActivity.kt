package com.example.face2life.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R

class PrivacySecurityActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy_security)

        // ================= BACK BUTTON =================
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Modern back gesture handling
        onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    finish()
                }
            }
        )

        // ================= CHANGE PASSWORD =================
        findViewById<LinearLayout>(R.id.btnChangePassword).setOnClickListener {
            startActivity(
                Intent(this, ChangePasswordActivity::class.java)
            )
        }

        // ================= SWITCHES =================
        val switchBiometric = findViewById<Switch>(R.id.switchBiometric)
        val switch2FA = findViewById<Switch>(R.id.switch2FA)

        switchBiometric.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(
                this,
                if (isChecked) "Biometric enabled" else "Biometric disabled",
                Toast.LENGTH_SHORT
            ).show()
        }

        switch2FA.setOnCheckedChangeListener { _, isChecked ->
            Toast.makeText(
                this,
                if (isChecked) "Two-Factor Authentication enabled"
                else "Two-Factor Authentication disabled",
                Toast.LENGTH_SHORT
            ).show()
        }

        // ================= DOWNLOAD DATA =================
        findViewById<LinearLayout>(R.id.btnDownloadData).setOnClickListener {
            Toast.makeText(
                this,
                "Preparing your data for download…",
                Toast.LENGTH_SHORT
            ).show()

            // TODO: Call backend API for data export
        }

        // ================= DELETE ACCOUNT =================
        findViewById<LinearLayout>(R.id.btnDeleteAccount).setOnClickListener {
            showDeleteAccountDialog()
        }
    }

    // ================= DELETE CONFIRMATION =================
    private fun showDeleteAccountDialog() {
        AlertDialog.Builder(this)
            .setTitle("Delete Account")
            .setMessage(
                "This action is permanent.\n\n" +
                        "Are you sure you want to delete your account?"
            )
            .setPositiveButton("Delete") { _, _ ->
                Toast.makeText(
                    this,
                    "Account deletion requested",
                    Toast.LENGTH_SHORT
                ).show()

                // TODO: Call delete account API
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
