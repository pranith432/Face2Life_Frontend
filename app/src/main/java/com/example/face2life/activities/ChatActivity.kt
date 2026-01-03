package com.example.face2life.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.face2life.R
import com.example.face2life.adapter.ChatAdapter
import com.example.face2life.model.ChatMessage
import android.widget.ImageView

class ChatActivity : AppCompatActivity() {
    private var awaitingAppHelpSelection = false

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: ChatAdapter
    private lateinit var bottomOptions: LinearLayout

    private val messages = ArrayList<ChatMessage>()
    private val handler = Handler(Looper.getMainLooper())

    // state flags
    private var awaitingScanConfirmation = false
    private var isBotTyping = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        recycler = findViewById(R.id.recyclerChat)
        bottomOptions = findViewById(R.id.layoutQuickReplies)

        adapter = ChatAdapter(messages)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Welcome
        addBotMessage(
            "Hi 👋 I’m Face2Life Assistant.\nHow can I help you today?"
        )

        showMainOptions()
    }

    // ================= CHAT HELPERS =================

    private fun addBotMessage(text: String) {
        showTyping()
        disableBottomOptions()

        handler.postDelayed({
            hideTyping()

            messages.add(ChatMessage(text, isBot = true))
            adapter.notifyItemInserted(messages.size - 1)
            recycler.scrollToPosition(messages.size - 1)

            enableBottomOptions()
        }, 900)
    }

    private fun addUserMessage(text: String) {
        messages.add(ChatMessage(text, isBot = false))
        adapter.notifyItemInserted(messages.size - 1)
        recycler.scrollToPosition(messages.size - 1)
    }

    // ================= TYPING DOTS =================

    private fun showTyping() {
        isBotTyping = true
        messages.add(ChatMessage("", isBot = true, isTyping = true))
        adapter.notifyItemInserted(messages.size - 1)
        recycler.scrollToPosition(messages.size - 1)
    }

    private fun hideTyping() {
        isBotTyping = false
        val index = messages.indexOfLast { it.isTyping }
        if (index != -1) {
            messages.removeAt(index)
            adapter.notifyItemRemoved(index)
        }
    }

    // ================= BOTTOM OPTIONS =================

    private fun showMainOptions() {
        bottomOptions.removeAllViews()

        addBottomButton("Skin Analysis")
        addBottomButton("Daily Care Tips")
        addBottomButton("Night Care Routine")
        addBottomButton("Lifestyle Tips")
        addBottomButton("App Help")
    }

    private fun showConfirmationOptions() {
        bottomOptions.removeAllViews()

        addBottomButton("Yes, Proceed")
        addBottomButton("No, Cancel")
    }

    private fun addBottomButton(text: String) {
        val btn = Button(this)
        btn.text = text
        btn.isEnabled = !isBotTyping

        btn.setOnClickListener {
            if (!isBotTyping) {
                handleOptionClick(text)
            }
        }

        bottomOptions.addView(btn)
    }

    private fun disableBottomOptions() {
        for (i in 0 until bottomOptions.childCount) {
            bottomOptions.getChildAt(i).isEnabled = false
        }
    }

    private fun enableBottomOptions() {
        for (i in 0 until bottomOptions.childCount) {
            bottomOptions.getChildAt(i).isEnabled = true
        }
    }

    // ================= OPTION HANDLER =================

    private fun handleOptionClick(option: String) {

        // ---------- APP HELP SUB-MENU ----------
        if (awaitingAppHelpSelection) {
            awaitingAppHelpSelection = false
            bottomOptions.removeAllViews()

            addUserMessage(option)

            when (option) {

                "Login Issues" -> addBotMessage(
                    "🔐 Login issues tips:\n" +
                            "• Ensure your email is registered\n" +
                            "• Check internet connection\n" +
                            "• Try resetting your password\n" +
                            "• Restart the app if needed"
                )

                "Image Upload Problems" -> addBotMessage(
                    "📸 Image upload tips:\n" +
                            "• Allow camera & storage permissions\n" +
                            "• Use proper lighting\n" +
                            "• Avoid blurry images\n" +
                            "• Check internet connection"
                )

                "Results Not Loading" -> addBotMessage(
                    "⏳ Results not loading tips:\n" +
                            "• Wait a few seconds after upload\n" +
                            "• Ensure stable internet\n" +
                            "• Retry scanning\n" +
                            "• Restart the app"
                )
            }

            addBotMessage("You can explore other features below 😊")
            showMainOptions()
            return
        }

        // ---------- SCAN CONFIRMATION FLOW ----------
        if (awaitingScanConfirmation) {
            awaitingScanConfirmation = false
            bottomOptions.removeAllViews()

            addUserMessage(option)

            when (option) {

                "Yes, Proceed" -> {
                    addBotMessage("Great 👍 Opening face scan for you.")

                    handler.postDelayed({
                        startActivity(Intent(this, ScanSetupActivity::class.java))
                    }, 800)
                }

                "No, Cancel" -> {
                    addBotMessage("No problem 🙂 You can explore other features below.")
                    showMainOptions()
                }
            }
            return
        }

        // ---------- NORMAL FLOW ----------
        addUserMessage(option)

        when (option) {

            "Skin Analysis" -> {
                addBotMessage(
                    "I can analyze your skin using a face scan.\n" +
                            "This helps detect pimples, dark circles and skin tone.\n\n" +
                            "Would you like to proceed?"
                )
                awaitingScanConfirmation = true
                showConfirmationOptions()
            }

            "Daily Care Tips" -> {
                addBotMessage(
                    "Recommended daily routine:\n" +
                            "• Cleanse twice a day\n" +
                            "• Drink water\n" +
                            "• Sleep well\n" +
                            "• Use sunscreen"
                )
                showMainOptions()
            }

            "Night Care Routine" -> {
                addBotMessage(
                    "Night care routine:\n" +
                            "• Remove makeup\n" +
                            "• Gentle cleanser\n" +
                            "• Moisturize\n" +
                            "• Proper sleep"
                )
                showMainOptions()
            }

            "Lifestyle Tips" -> {
                addBotMessage(
                    "Healthy lifestyle tips:\n" +
                            "• Regular exercise\n" +
                            "• Balanced diet\n" +
                            "• Stress management"
                )
                showMainOptions()
            }

            "App Help" -> {
                addBotMessage(
                    "I can help you with common app issues.\n" +
                            "Please choose a problem below 👇"
                )
                awaitingAppHelpSelection = true
                bottomOptions.removeAllViews()

                addBottomButton("Login Issues")
                addBottomButton("Image Upload Problems")
                addBottomButton("Results Not Loading")
            }
        }
    }

}
