package com.example.face2life.activities

import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.face2life.R

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // Containers (MATCH XML)
        val issuesContainer = findViewById<LinearLayout>(R.id.issuesContainer)
        val remediesContainer = findViewById<LinearLayout>(R.id.remediesContainer)
        val routineContainer = findViewById<LinearLayout>(R.id.routineContainer)

        // Back button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // Data from intent
        val pimples = intent.getStringExtra("pimples") ?: ""
        val darkCircles = intent.getStringExtra("darkCircles") ?: ""
        val skinTone = intent.getStringExtra("skinTone") ?: ""
        val remediesList =
            intent.getStringArrayListExtra("remedies") ?: arrayListOf()

        /* ================= FACE ANALYSIS SUMMARY ================= */
        val issues = listOf(pimples, darkCircles, skinTone)
            .filter { it.isNotBlank() }

        if (issues.isEmpty()) {
            issuesContainer.addView(
                createBox(
                    "Face analysis details are unavailable.",
                    BoxType.ISSUE
                )
            )
        } else {
            issues.forEach {
                issuesContainer.addView(createBox(it, BoxType.ISSUE))
            }
        }

        /* ================= RECOMMENDED REMEDIES ================= */
        if (remediesList.isEmpty()) {
            remediesContainer.addView(
                createBox(
                    "Follow a healthy daily skincare routine.",
                    BoxType.REMEDY
                )
            )
        } else {
            remediesList.forEach {
                remediesContainer.addView(createBox(it, BoxType.REMEDY))
            }
        }

        /* ================= DAILY CARE ROUTINE ================= */
        /* ================= DAILY CARE ROUTINE ================= */
        val routineList = mutableListOf<String>()

        routineList.add("Morning: Cleanse your face gently to remove oil and impurities.")

        if (skinTone.contains("uneven", true)) {
            routineList.add("Morning: Apply sunscreen to protect and even out skin tone.")
        }

        routineList.add("Mid-morning: Avoid touching your face with unclean hands.")

        routineList.add("Afternoon: Drink water regularly to stay hydrated.")

        if (darkCircles.contains("present", true) || darkCircles.contains("visible", true)) {
            routineList.add("Afternoon: Reduce screen time and rest your eyes periodically.")
        }

        if (pimples.contains("detected", true) || pimples.contains("visible", true)) {
            routineList.add("Evening: Avoid picking pimples to prevent scarring.")
        }

        routineList.add("Evening: Follow a light skincare routine before bed.")

        routineList.add("Night: Get 7–8 hours of quality sleep for skin recovery.")

        /* ✅ ENSURE MINIMUM 6 ITEMS (HARD GUARANTEE) */
        val fallbackRoutines = listOf(
            "Use a clean towel and pillowcase daily.",
            "Avoid excessive sun exposure during peak hours.",
            "Maintain a balanced diet with fruits and vegetables.",
            "Keep your skincare products suitable for your skin type."
        )

        var index = 0
        while (routineList.size < 6 && index < fallbackRoutines.size) {
            routineList.add(fallbackRoutines[index])
            index++
        }

        /* Render routine boxes */
        routineList.forEach {
            routineContainer.addView(createBox(it, BoxType.ROUTINE))
        }

    }

    /* ================= COLORED BOX CREATOR ================= */

    private fun createBox(text: String, type: BoxType): TextView {

        val bgRes = when (type) {
            BoxType.ISSUE -> R.drawable.bg_issue_box
            BoxType.REMEDY -> R.drawable.bg_remedy_box
            BoxType.ROUTINE -> R.drawable.bg_routine_box
        }

        return TextView(this).apply {
            this.text = text
            textSize = 16.5f
            setTextColor(0xFF333333.toInt())
            background = getDrawable(bgRes)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = 12
            layoutParams = params
        }
    }


    enum class BoxType {
        ISSUE, REMEDY, ROUTINE
    }
}
