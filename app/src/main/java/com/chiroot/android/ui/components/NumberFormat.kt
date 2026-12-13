package com.chiroot.android.ui.components

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Indonesian number formatting shared by the app and the recap.
 *
 * The recap uses "." as the thousands separator (9.063) and "·" between facts,
 * matching the published report. Kept as an object with pure functions so it is
 * unit-testable without Android.
 */
object NumberFormat {

    private val symbols = DecimalFormatSymbols(Locale("in", "ID")).apply {
        groupingSeparator = '.'
    }
    private val grouped = DecimalFormat("#,##0", symbols)

    /** 9063 -> "9.063" */
    fun thousands(value: Int): String = grouped.format(value.toLong())

    /** 9063 -> "9.063 menit" */
    fun minutes(value: Int): String = "${thousands(value)} menit"

    /** 888 minutes -> "14 jam 48 menit" (omits the hour part when zero). */
    fun hoursAndMinutes(totalMinutes: Int): String {
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours <= 0 -> "$minutes menit"
            minutes == 0 -> "$hours jam"
            else -> "$hours jam $minutes menit"
        }
    }

    /** Percentage change from [previous] to [current], rounded. Null when undefined. */
    fun percentDelta(current: Int, previous: Int): Int? {
        if (previous <= 0) return null
        return ((current - previous).toDouble() / previous * 100.0).roundToInt()
    }

    /**
     * "Rabu, 12 Nov" from contract fields.
     *
     * Strict shape check (ISO `YYYY-MM-DD`) so a localised or reversed date can never
     * be silently misread as a different day.
     */
    fun busiestDay(dayOfWeek: String, date: String): String? {
        val parts = date.split("-")
        if (parts.size != 3) return null
        if (parts[0].length != 4) return null
        if (parts[1].length != 2 || parts[2].length != 2) return null
        val month = parts[1].toIntOrNull()?.takeIf { it in 1..12 } ?: return null
        val day = parts[2].toIntOrNull()?.takeIf { it in 1..31 } ?: return null
        return "$dayOfWeek, $day ${MONTHS[month - 1]}"
    }

    /**
     * "TOP 29% DARI TOTAL WAKTU DENGAR KAMU".
     * The report prints the share rounded to the nearest whole percent.
     */
    fun topShare(percent: Double?): Int? =
        percent?.let { abs(it).roundToInt().coerceIn(0, 100) }

    private val MONTHS = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )
}
