package com.example.face2life.model

data class AnalyzeResponse(
    val status: Boolean? = false,
    val pimples: String? = "",
    val darkCircles: String? = "",
    val skinTone: String? = "",
    val remedies: List<String>? = emptyList()
)
