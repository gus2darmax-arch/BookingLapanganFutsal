package com.example.bookinglapanganfutsal.ui.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateTimeFormatter {

    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    private val storageDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayTimeFormat = SimpleDateFormat("HH:mm", Locale.US)

    fun formatDisplayDate(dateString: String): String {
        return runCatching {
            val date = storageDateFormat.parse(dateString)
            if (date != null) displayDateFormat.format(date) else dateString
        }.getOrDefault(dateString)
    }

    fun formatRelativeDate(dateString: String): String {
        val today = formatTodayForStorage()
        val yesterday = run {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            storageDateFormat.format(cal.time)
        }
        return when (dateString) {
            today -> "Hari ini"
            yesterday -> "Kemarin"
            else -> formatDisplayDate(dateString)
        }
    }

    fun formatTodayForStorage(): String = storageDateFormat.format(Calendar.getInstance().time)

    fun millisToStorageDate(millis: Long): String = storageDateFormat.format(millis)

    fun storageDateToMillis(dateString: String): Long? {
        return runCatching { storageDateFormat.parse(dateString)?.time }.getOrNull()
    }

    fun formatTime(hour: Int, minute: Int): String {
        return String.format(Locale.US, "%02d:%02d", hour, minute)
    }

    fun parseTime(time: String): Pair<Int, Int> {
        val parts = time.split(":")
        return Pair(parts.getOrElse(0) { "0" }.toInt(), parts.getOrElse(1) { "0" }.toInt())
    }

    fun formatCurrency(amount: Int): String {
        return NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(amount)
    }

    fun getCurrentTimeString(): String {
        val cal = Calendar.getInstance()
        return formatTime(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }

    fun isPastBooking(tanggal: String, jamSelesai: String): Boolean {
        val today = formatTodayForStorage()
        if (tanggal < today) return true
        if (tanggal > today) return false
        return jamSelesai <= getCurrentTimeString()
    }

    fun isCurrentlyOccupied(tanggal: String, jamMulai: String, jamSelesai: String): Boolean {
        val today = formatTodayForStorage()
        if (tanggal != today) return false
        val now = getCurrentTimeString()
        return now >= jamMulai && now < jamSelesai
    }

    fun getRemainingTimeText(tanggal: String, jamSelesai: String): String? {
        val today = formatTodayForStorage()
        if (tanggal != today) return null
        val now = getCurrentTimeString()
        if (now >= jamSelesai) return null

        val endMillis = storageDateToMillis(today)?.let { dayStart ->
            val (h, m) = parseTime(jamSelesai)
            dayStart + TimeUnit.HOURS.toMillis(h.toLong()) + TimeUnit.MINUTES.toMillis(m.toLong())
        } ?: return null

        val diff = endMillis - System.currentTimeMillis()
        if (diff <= 0) return null

        val hours = TimeUnit.MILLISECONDS.toHours(diff)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(diff) % 60
        return when {
            hours > 0 -> "Sisa $hours Jam Lagi"
            minutes > 0 -> "Sisa $minutes Menit Lagi"
            else -> "Sisa Sebentar Lagi"
        }
    }
}
