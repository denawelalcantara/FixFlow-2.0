package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Formatters {
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    private val shortDateFormat = SimpleDateFormat("dd MMM yyyy", Locale("es", "DO"))
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale("es", "DO"))

    fun nowIsoUtc(): String = synchronized(isoFormat) {
        isoFormat.format(Date())
    }

    fun formatShortDate(isoUtc: String): String = runCatching {
        val parsed = synchronized(isoFormat) { isoFormat.parse(isoUtc) }
        if (parsed != null) shortDateFormat.format(parsed) else isoUtc.take(10)
    }.getOrDefault(isoUtc.take(10))

    fun formatDateTime(isoUtc: String): String = runCatching {
        val parsed = synchronized(isoFormat) { isoFormat.parse(isoUtc) }
        if (parsed != null) dateTimeFormat.format(parsed) else isoUtc
    }.getOrDefault(isoUtc)

    fun formatCurrencyRd(amount: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }
        return "RD$ ${nf.format(amount)}"
    }

    fun initialsOf(fullName: String): String {
        val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "FF"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts[0].first()}${parts[1].first()}".uppercase()
        }
    }

    fun firstNameOf(fullName: String): String {
        return fullName.trim().split(Regex("\\s+")).firstOrNull()?.takeIf { it.isNotBlank() } ?: fullName
    }
}
