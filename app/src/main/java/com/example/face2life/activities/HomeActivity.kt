package com.example.face2life.activities

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.face2life.R
import com.example.face2life.network.ApiClient
import kotlin.random.Random
import android.view.animation.AnimationUtils
import com.example.face2life.activities.ChatActivity
class HomeActivity : AppCompatActivity() {

    private val PREF_WELLNESS_ANIM = "prefWellnessAnim"
    private lateinit var bubble1: ImageView
    private lateinit var bubble2: ImageView
    private lateinit var bubble3: ImageView

    private lateinit var prefs: SharedPreferences

    // Top
    private lateinit var tvUserName: TextView
    private lateinit var btnScanNow: View
    private lateinit var imgProfileTop: ImageView

    // Game card
    private lateinit var btnPlayGame: Button
    private lateinit var cloud1: ImageView
    private lateinit var cloud2: ImageView
    private lateinit var itemGood1: ImageView
    private lateinit var itemGood2: ImageView
    private lateinit var itemGood3: ImageView
    private lateinit var itemBad1: ImageView
    private lateinit var itemBad2: ImageView
    private lateinit var itemBad3: ImageView

    // Wellness
    private lateinit var tvWellness1: TextView
    private lateinit var tvWellness2: TextView
    private lateinit var tvWellness3: TextView

    private val wellnessSentences = listOf(
        "Drinking enough water helps maintain healthy skin balance.",
        "Getting quality sleep supports natural skin repair.",
        "Regular cleansing removes dirt and excess oil.",
        "Using sunscreen daily helps protect skin from damage.",
        "Balanced meals contribute to better skin health.",
        "Taking short breaks helps reduce daily stress.",
        "Maintaining a consistent sleep schedule benefits the skin.",
        "Gentle skincare routines help prevent irritation.",
        "Staying hydrated supports overall body function.",
        "Reducing screen time can help prevent eye strain.",
        "Daily physical activity improves circulation.",
        "Proper rest helps the skin recover overnight.",
        "Managing stress supports overall wellness.",
        "Using mild products helps maintain skin balance.",
        "Avoiding frequent face touching helps reduce breakouts.",
        "Adequate hydration supports skin elasticity.",
        "Eating fruits and vegetables supports skin nutrition.",
        "Consistent routines lead to better long-term results.",
        "Regular movement helps reduce fatigue.",
        "Healthy sleep patterns benefit skin and mind."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        prefs = getSharedPreferences("face2life", MODE_PRIVATE)
        val chatBtn = findViewById<ImageView>(R.id.btnChatAI_Overlay)
        val sparkle = findViewById<TextView>(R.id.sparkleBadge)

        sparkle.startAnimation(
            AnimationUtils.loadAnimation(this, R.anim.pulse_subtle)
        )
        chatBtn.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java)
            startActivity(intent)
        }
        // ===== Bind Views =====
        tvUserName = findViewById(R.id.tvUserName)
        btnScanNow = findViewById(R.id.btnScanNow)
        imgProfileTop = findViewById(R.id.imgProfileTop)
        bubble1 = findViewById(R.id.bubble1)
        bubble2 = findViewById(R.id.bubble2)
        bubble3 = findViewById(R.id.bubble3)

        btnPlayGame = findViewById(R.id.btnPlayGame)
        cloud1 = findViewById(R.id.cloud1)
        cloud2 = findViewById(R.id.cloud2)
        itemGood1 = findViewById(R.id.itemGood1)
        itemGood2 = findViewById(R.id.itemGood2)
        itemGood3 = findViewById(R.id.itemGood3)
        itemBad1 = findViewById(R.id.itemBad1)
        itemBad2 = findViewById(R.id.itemBad2)
        itemBad3 = findViewById(R.id.itemBad3)

        tvWellness1 = findViewById(R.id.tvWellness1)
        tvWellness2 = findViewById(R.id.tvWellness2)
        tvWellness3 = findViewById(R.id.tvWellness3)

        // ===== Clicks =====

        btnScanNow.setOnClickListener {
            startActivity(Intent(this, ScanSetupActivity::class.java))
        }

        btnPlayGame.setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java))
        }

        findViewById<ImageView>(R.id.navScan).setOnClickListener {
            startActivity(Intent(this, ScanSetupActivity::class.java))
        }

        findViewById<ImageView>(R.id.navTips).setOnClickListener {
            startActivity(Intent(this, TipsActivity::class.java))
        }

        findViewById<ImageView>(R.id.navProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        imgProfileTop.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
        startGameAnimations()
        showWellness()
    }

    // ================= USER =================

    private fun loadUserData() {
        val username = prefs.getString("username", "User")
        val profileImage = prefs.getString("profile_image", null)

        tvUserName.text = username

        if (!profileImage.isNullOrEmpty()) {
            Glide.with(this)
                .load(ApiClient.IMAGE_BASE_URL + profileImage.replace("uploads/", ""))
                .circleCrop()
                .placeholder(R.drawable.profile_placeholder)
                .into(imgProfileTop)
        } else {
            imgProfileTop.setImageResource(R.drawable.profile_placeholder)
        }
    }

    // ================= GAME ANIMATIONS =================

    private fun startGameAnimations() {
        moveCloud(cloud1, 180f, 9000)
        moveCloud(cloud2, -220f, 11000)

        dropItem(itemGood1, 3200)
        dropItem(itemGood2, 3500)
        dropItem(itemGood3, 3800)
        dropItem(itemBad1, 3300)
        dropItem(itemBad2, 3600)
        dropItem(itemBad3, 4000)
    }

    private fun moveCloud(view: ImageView, distance: Float, duration: Long) {
        view.animate()
            .translationX(distance)
            .setDuration(duration)
            .setInterpolator(LinearInterpolator())
            .withEndAction {
                view.animate()
                    .translationX(0f)
                    .setDuration(duration)
                    .setInterpolator(LinearInterpolator())
                    .withEndAction {
                        moveCloud(view, distance, duration)
                    }
                    .start()
            }
            .start()
    }

    private fun dropItem(view: ImageView, duration: Long) {
        val limit = resources.displayMetrics.heightPixels * 0.001f

        // 🔴 Always clear previous animations
        view.animate().cancel()
        view.clearAnimation()

        // Reset state for new fall
        view.translationY = -220f
        view.translationX = Random.nextInt(-60, 60).toFloat()
        view.alpha = 1f

        // 1️⃣ FALL ANIMATION (same as your original)
        view.animate()
            .translationY(limit)
            .setDuration(duration)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {

                // 2️⃣ WAIT until 5 seconds total, then FADE
                view.postDelayed({

                    view.animate()
                        .alpha(0f)
                        .setDuration(600)
                        .withEndAction {

                            // 3️⃣ AFTER FADE → START NEXT FALL
                            view.postDelayed({
                                dropItem(view, duration)
                            }, 300)

                        }
                        .start()

                }, 5000)

            }
            .start()
    }


    // ================= WELLNESS =================

    private fun showWellness() {
        val tips = wellnessSentences.shuffled().take(3)

        tvWellness1.text = tips[0]
        tvWellness2.text = tips[1]
        tvWellness3.text = tips[2]

        val views = listOf(tvWellness1, tvWellness2, tvWellness3)
        val firstLaunch = !prefs.getBoolean(PREF_WELLNESS_ANIM, false)

        if (firstLaunch) {
            views.forEach {
                it.alpha = 0f
                it.translationY = 20f
                it.visibility = View.VISIBLE
            }

            views.forEachIndexed { index, tv ->
                tv.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(350)
                    .setStartDelay(index * 180L)
                    .withEndAction {
                        prefs.edit().putBoolean(PREF_WELLNESS_ANIM, true).apply()
                    }
                    .start()
            }
        } else {
            views.forEach {
                it.alpha = 1f
                it.translationY = 0f
                it.visibility = View.VISIBLE
            }
        }
    }
    private fun startBubbleAnimations() {
        animateBubble(bubble1, 120f, 15000)
        animateBubble(bubble2, -160f, 18000)
        animateBubble(bubble3, 200f, 20000)
    }

    private fun animateBubble(view: ImageView, distance: Float, duration: Long) {
        view.animate()
            .translationYBy(distance)
            .rotationBy(360f)
            .setDuration(duration)
            .setInterpolator(LinearInterpolator())
            .withEndAction {
                view.animate()
                    .translationYBy(-distance)
                    .rotationBy(360f)
                    .setDuration(duration)
                    .setInterpolator(LinearInterpolator())
                    .withEndAction {
                        animateBubble(view, distance, duration)
                    }
                    .start()
            }
            .start()
    }

}
