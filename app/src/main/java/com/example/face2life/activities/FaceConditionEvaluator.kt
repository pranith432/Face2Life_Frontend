package com.example.face2life.utils

data class FaceConditions(
    val pimplesVisible: Boolean,
    val darkCirclesVisible: Boolean,
    val skinToneUneven: Boolean
)

object FaceConditionEvaluator {

    fun evaluate(
        pimples: String,
        darkCircles: String,
        skinTone: String
    ): FaceConditions {

        return FaceConditions(
            pimplesVisible = pimples.contains("visible", true),
            darkCirclesVisible = darkCircles.contains("visible", true),
            skinToneUneven = skinTone.contains("uneven", true)
        )
    }
}
