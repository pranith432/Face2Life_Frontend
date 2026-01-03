package com.example.face2life.activities

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R

class TipsActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tips)

        val btnBack = findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnTouchListener { v, event ->
            v.parent.requestDisallowInterceptTouchEvent(true)

            if (event.action == android.view.MotionEvent.ACTION_UP) {
                finish()
            }
            true
        }


        val pimples = intent.getStringExtra("pimples").orEmpty()
        val darkCircles = intent.getStringExtra("darkCircles").orEmpty()
        val skinTone = intent.getStringExtra("skinTone").orEmpty()

        val container = findViewById<LinearLayout>(R.id.scheduleContainer)

        val tips = mutableListOf<Triple<String, String, String>>()

        tips.add(Triple("Morning", "Gentle Face Cleansing",
            "Wash your face gently to remove oil and impurities."))

        if (skinTone.contains("uneven", true)) {
            tips.add(Triple("Morning", "Sun Protection",
                "Apply sunscreen to help even out skin tone."))
        }

        if (darkCircles.contains("visible", true)) {
            tips.add(Triple("Afternoon", "Eye Care",
                "Use a cold compress and reduce screen exposure."))
        }

        tips.add(Triple("Afternoon", "Hydration",
            "Drink water regularly to keep skin hydrated."))

        if (pimples.contains("visible", true)) {
            tips.add(Triple("Evening", "Avoid Touching Face",
                "Avoid touching pimples to prevent irritation."))
        } else {
            tips.add(Triple("Evening", "Light Skincare",
                "Cleanse and moisturize before bedtime."))
        }

        tips.add(Triple("Night", "Quality Sleep",
            "Get 7–8 hours of sleep for skin recovery."))

        while (tips.size < 6) {
            tips.add(Triple("Anytime", "Healthy Lifestyle",
                "Maintain a balanced diet and manage stress."))
        }

        // Prepare views (hidden)
        val views = tips.map {
            createTipView(it.first, it.second, it.third).apply {
                visibility = View.INVISIBLE
                container.addView(this)
            }
        }

        val anim = AnimationUtils.loadAnimation(this, R.anim.fade_slide_in_left)

        // Start slow animation chain
        animateSlowly(views, anim, 0)
    }

    private fun animateSlowly(
        views: List<View>,
        anim: Animation,
        index: Int
    ) {
        if (index >= views.size) return

        val view = views[index]
        view.visibility = View.VISIBLE
        view.startAnimation(anim)

        anim.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}

            override fun onAnimationEnd(animation: Animation?) {
                view.clearAnimation() // stays static

                // ⏳ WAIT before next card
                handler.postDelayed({
                    animateSlowly(views, anim, index + 1)
                }, 40) // ← GAP between cards (controls slowness)
            }

            override fun onAnimationRepeat(animation: Animation?) {}
        })
    }

    private fun createTipView(time: String, title: String, desc: String): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 24, 28, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20 }
            background = roundedBg()
        }

        card.addView(TextView(this).apply {
            text = time
            textSize = 13f
            setTextColor(Color.parseColor("#6A5AE0"))
            setTypeface(null, android.graphics.Typeface.BOLD)
        })

        card.addView(TextView(this).apply {
            text = title
            textSize = 16f
            setTextColor(Color.BLACK)
            setTypeface(null, android.graphics.Typeface.BOLD)
        })

        card.addView(TextView(this).apply {
            text = desc
            textSize = 14f
            setTextColor(Color.DKGRAY)
        })

        return card
    }

    private fun roundedBg(): GradientDrawable =
        GradientDrawable().apply {
            cornerRadius = 28f
            setColor(Color.parseColor("#F5F6FA"))
        }
}
