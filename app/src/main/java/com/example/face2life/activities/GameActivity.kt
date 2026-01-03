package com.example.face2life.activities

import android.app.Dialog
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.animation.AccelerateInterpolator
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R
import kotlin.math.max
import kotlin.random.Random

class GameActivity : AppCompatActivity() {

    // =========================
    // UI
    // =========================
    private lateinit var gameRoot: FrameLayout
    private lateinit var player: ImageView
    private lateinit var tvScore: TextView
    private lateinit var btnExit: Button
    private lateinit var btnPause: Button
    private lateinit var btnLeft: Button
    private lateinit var btnRight: Button

    // =========================
    // GAME STATE
    // =========================
    private lateinit var prefs: SharedPreferences
    private var score = 0
    private var highScore = 0
    private var isGameRunning = true
    private var isPaused = false
    private var isHardMode = false

    // =========================
    // HANDLER & TIMERS
    // =========================
    private val handler = Handler(Looper.getMainLooper())
    private val gameDuration = 5 * 60 * 1000L

    // =========================
    // ITEMS
    // =========================
    private val goodItems = listOf(
        R.drawable.good_water,
        R.drawable.good_fruit,
        R.drawable.good_vegetable
    )

    private val badItems = listOf(
        R.drawable.bad_burger,
        R.drawable.bad_cigarette,
        R.drawable.bad_oily_food
    )

    // =========================
    // PRECISE OUTLINE COLLISION
    // =========================
    private fun isTouchingPlayer(item: ImageView, player: ImageView): Boolean {

        val itemBottom = item.y + item.height
        val playerTop = player.y

        val itemLeft = item.x
        val itemRight = item.x + item.width
        val playerLeft = player.x
        val playerRight = player.x + player.width

        val horizontalTouch =
            itemRight > playerLeft && itemLeft < playerRight

        // Small tolerance (outline only, no radius)
        val verticalTouch =
            itemBottom >= playerTop && itemBottom <= playerTop + 6

        return horizontalTouch && verticalTouch
    }

    // =========================
    // ACTIVITY
    // =========================
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        gameRoot = findViewById(R.id.gameRoot)
        player = findViewById(R.id.player)
        tvScore = findViewById(R.id.tvScore)
        btnExit = findViewById(R.id.btnExit)
        btnPause = findViewById(R.id.btnPause)
        btnLeft = findViewById(R.id.btnLeft)
        btnRight = findViewById(R.id.btnRight)

        prefs = getSharedPreferences("game_prefs", MODE_PRIVATE)
        highScore = prefs.getInt("high_score", 0)
        updateScoreUI()

        btnLeft.setOnClickListener { if (!isPaused) movePlayer(-90f) }
        btnRight.setOnClickListener { if (!isPaused) movePlayer(90f) }

        btnPause.setOnClickListener { togglePause() }
        btnExit.setOnClickListener { endGame(true) }

        startGameTimer()
        startDifficultyTimer()
        startSpawner()
    }

    // =========================
    // PLAYER MOVEMENT
    // =========================
    private fun movePlayer(dx: Float) {
        val screenWidth = gameRoot.width.toFloat()
        val baseX = (screenWidth - player.width) / 2
        val newX = player.translationX + dx
        val minX = -baseX
        val maxX = screenWidth - baseX - player.width
        player.translationX = newX.coerceIn(minX, maxX)
    }

    // =========================
    // PAUSE
    // =========================
    private fun togglePause() {
        isPaused = !isPaused
        btnPause.text = if (isPaused) "Resume" else "Pause"
    }

    // =========================
    // GAME TIMER
    // =========================
    private fun startGameTimer() {
        handler.postDelayed({ endGame(false) }, gameDuration)
    }

    // =========================
    // DIFFICULTY
    // =========================
    private fun startDifficultyTimer() {
        handler.postDelayed({ isHardMode = true }, 15_000)
    }

    // =========================
    // SPAWNER
    // =========================
    private fun startSpawner() {
        handler.post(object : Runnable {
            override fun run() {
                if (!isGameRunning) return

                if (!isPaused) {
                    repeat(Random.nextInt(2, 4)) {
                        spawnItem()
                    }
                }

                handler.postDelayed(this, if (isHardMode) 800 else 1200)
            }
        })
    }

    // =========================
    // CREATE ITEM
    // =========================
    private fun spawnItem() {
        val isGood = Random.nextBoolean()
        val item = ImageView(this)

        val sizeDp = if (isGood) 56 else 60
        val sizePx = (sizeDp * resources.displayMetrics.density).toInt()
        item.layoutParams = FrameLayout.LayoutParams(sizePx, sizePx)

        item.setImageResource(
            if (isGood) goodItems.random() else badItems.random()
        )

        gameRoot.addView(item)
        startDrop(item, isGood)
    }

    // =========================
    // DROP + TOUCH COLLISION
    // =========================
    private fun startDrop(item: ImageView, isGood: Boolean) {
        if (!isGameRunning) return

        val screenHeight = gameRoot.height.toFloat()
        val screenWidth = gameRoot.width.toFloat()
        val maxX = max(0f, screenWidth - item.width - 20f)

        item.translationX = Random.nextFloat() * maxX
        item.translationY = -120f

        val speed = if (isHardMode) {
            if (isGood) Random.nextLong(2800, 3600)
            else Random.nextLong(2200, 3000)
        } else {
            if (isGood) Random.nextLong(4200, 5200)
            else Random.nextLong(3200, 4200)
        }

        if (!isGood) {
            item.animate()
                .rotationBy(if (isHardMode) 720f else 360f)
                .setDuration(speed)
                .start()
        }

        item.animate()
            .translationY(screenHeight - 220f)
            .setDuration(speed)
            .setInterpolator(AccelerateInterpolator())
            .setUpdateListener {

                if (!isPaused && isTouchingPlayer(item, player)) {

                    item.animate().cancel()
                    gameRoot.removeView(item)

                    val delta = if (isGood) 10 else -10
                    score += delta

                    showFloatingText(
                        if (isGood) "+10" else "-10",
                        isGood
                    )

                    if (score > highScore) {
                        highScore = score
                        prefs.edit().putInt("high_score", highScore).apply()
                    }

                    updateScoreUI()
                }
            }
            .withEndAction {
                gameRoot.removeView(item)
            }
            .start()
    }

    // =========================
    // FLOATING SCORE
    // =========================
    private fun showFloatingText(text: String, isGood: Boolean) {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 22f
        tv.setTextColor(
            if (isGood) 0xFF2ECC71.toInt() else 0xFFE74C3C.toInt()
        )

        val params = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        )
        params.gravity = Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
        params.bottomMargin = 260
        tv.layoutParams = params

        gameRoot.addView(tv)

        tv.animate()
            .translationYBy(-140f)
            .alpha(0f)
            .setDuration(900)
            .withEndAction { gameRoot.removeView(tv) }
            .start()
    }

    // =========================
    // SCORE UI
    // =========================
    private fun updateScoreUI() {
        tvScore.text = "Score: $score | High: $highScore"
    }

    // =========================
    // END GAME
    // =========================
    private fun endGame(byUser: Boolean) {
        isGameRunning = false
        handler.removeCallbacksAndMessages(null)

        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_time_up)
        dialog.setCancelable(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialog.findViewById<TextView>(R.id.tvScore).text = "Score: $score"
        dialog.findViewById<TextView>(R.id.tvHighScore).text = "Highest: $highScore"

        dialog.findViewById<Button>(R.id.btnReplay).setOnClickListener {
            dialog.dismiss()
            recreate()
        }

        dialog.findViewById<Button>(R.id.btnExit).setOnClickListener {
            dialog.dismiss()
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        dialog.show()
    }

    override fun onDestroy() {
        super.onDestroy()
        isGameRunning = false
        handler.removeCallbacksAndMessages(null)
    }
}
