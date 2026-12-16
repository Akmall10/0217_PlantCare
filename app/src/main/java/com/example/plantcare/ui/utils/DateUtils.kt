package com.example.plantcare.ui.utils

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Mengubah tanggal dari server (YYYY-MM-DD atau ISO UTC) menjadi YYYY-MM-DD menurut WIB. */
fun String?.toTanggal(): String {
    if (this.isNullOrBlank()) return "-"
    if (length <= 10) return take(10)
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(substring(0, 19)) ?: return take(10)
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }.format(date)
    } catch (e: Exception) {
        take(10)
    }
}