package com.example.core

import java.security.MessageDigest
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurrencyUtils {
    private val ngnFormat: NumberFormat by lazy {
        NumberFormat.getNumberInstance(Locale.Builder().setLanguage("en").setRegion("NG").build()).apply {
            maximumFractionDigits = 0
        }
    }

    fun formatNaira(amount: Double): String {
        val sign = if (amount < 0) "-" else ""
        return "${sign}₦${ngnFormat.format(kotlin.math.abs(amount).toLong())}"
    }

    fun formatNaira(amount: Long): String = formatNaira(amount.toDouble())

    fun parseAmount(raw: String): Double {
        val cleaned = raw.replace(",", "").replace("₦", "").trim()
        return cleaned.toDoubleOrNull() ?: 0.0
    }

    fun formatDateTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun todayKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
