package com.example.face2life.model
data class ChatMessage(
    val message: String,
    val isBot: Boolean,
    val isTyping: Boolean = false
)
