package com.liftlogix.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

fun startOfDay(epochMs: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = epochMs
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

fun endOfDay(epochMs: Long): Long = startOfDay(epochMs) + 86_400_000L

fun todayStart(): Long = startOfDay(System.currentTimeMillis())

fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val dir = File(context.filesDir, "images")
        dir.mkdirs()
        val file = File(dir, "img_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun calculateBmi(weightKg: Float, heightCm: Float): Float {
    val hm = heightCm / 100f
    return weightKg / (hm * hm)
}

fun bmiCategory(bmi: Float): String = when {
    bmi < 18.5f -> "Underweight"
    bmi < 25f   -> "Normal"
    bmi < 30f   -> "Overweight"
    else        -> "Obese"
}

fun calculateMaintenance(weightKg: Float, heightCm: Float): Int {
    val bmr = 10 * weightKg + 6.25f * heightCm - 5 * 25 + 5
    return (bmr * 1.5f).toInt()
}

fun calculateCut(maintenance: Int): Int = maintenance - 500
fun calculateBulk(maintenance: Int): Int = maintenance + 300
