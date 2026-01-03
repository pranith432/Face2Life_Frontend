package com.example.face2life.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R

class HelpActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help)

        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // FAQ toggle logic
        setupFaq(R.id.q1, R.id.a1)
        setupFaq(R.id.q2, R.id.a2)
        setupFaq(R.id.q3, R.id.a3)

        // Email click → open Gmail
        findViewById<TextView>(R.id.tvEmail).setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:face2lifeoffice@gmail.com")
            }
            startActivity(intent)
        }
    }

    private fun setupFaq(questionId: Int, answerId: Int) {
        val question = findViewById<TextView>(questionId)
        val answer = findViewById<TextView>(answerId)

        question.setOnClickListener {
            answer.visibility =
                if (answer.visibility == View.GONE) View.VISIBLE else View.GONE
        }
    }
}
