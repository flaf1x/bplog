package ru.flaf1x.bplog.util

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import ru.flaf1x.bplog.R

enum class BPCategory(@StringRes val labelRes: Int, val color: Color) {
    LOW(R.string.bp_low, Color(0xFF03A9F4)), // Light Blue
    NORMAL(R.string.bp_normal, Color(0xFF4CAF50)), // Green
    ELEVATED(R.string.bp_elevated, Color(0xFFFFC107)), // Amber
    HIGH(R.string.bp_high, Color(0xFFB71C1C)) // Red
}

fun analyzeBP(systolic: Int, diastolic: Int): BPCategory {
    return when {
        systolic >= 140 || diastolic >= 90 -> BPCategory.HIGH
        systolic >= 120 || diastolic >= 80 -> BPCategory.ELEVATED
        systolic < 90 || diastolic < 60 -> BPCategory.LOW
        else -> BPCategory.NORMAL
    }
}
