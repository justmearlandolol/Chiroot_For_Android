package com.chiroot.android.core.time

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Availability window for the **yearly** recap.
 *
 * Product rule (explicit requirement):
 *  - The recap unlocks at **23:56 WIB** on 31 December (4 minutes before the new year).
 *  - It stays visible for **3 days only**, counted from the start of the new year:
 *    31 Dec 23:56 -> 3 Jan 23:56 (Asia/Jakarta).
 *  - Outside that window the recap entry is hidden entirely (no 6th nav item, no banner).
 *
 * The monthly equivalent is intentionally NOT implemented: this app ships a
 * yearly recap only (see docs/YEARLY_RECAP_SPEC.md).
 */
object RecapSchedule {

    val JakartaZone: ZoneId = ZoneId.of("Asia/Jakarta")

    /** Minutes past 23:00 at which the recap unlocks: 23:56. */
    const val OPEN_HOUR = 23
    const val OPEN_MINUTE = 56

    /** How long the recap stays available, in days. */
    const val VISIBLE_DAYS = 3L

    data class Window(
        val year: Int,
        val opensAt: Instant,
        val closesAt: Instant
    ) {
        fun contains(now: Instant): Boolean =
            !now.isBefore(opensAt) && now.isBefore(closesAt)
    }

    /**
     * Window for the recap of [year]: opens 31 Dec [year] 23:56 WIB and closes
     * 3 Jan [year]+1 23:56 WIB.
     */
    fun yearlyWindow(year: Int, zone: ZoneId = JakartaZone): Window {
        val opens = ZonedDateTime.of(
            LocalDateTime.of(year, 12, 31, OPEN_HOUR, OPEN_MINUTE),
            zone
        ).toInstant()
        return Window(
            year = year,
            opensAt = opens,
            closesAt = opens.plusSeconds(VISIBLE_DAYS * 24 * 60 * 60)
        )
    }

    /** True when [now] falls inside the recap window of [year]. */
    fun isVisible(now: Instant, year: Int, zone: ZoneId = JakartaZone): Boolean =
        yearlyWindow(year, zone).contains(now)

    /**
     * The recap year currently on screen for [now], or null when no window is open.
     *
     * A recap for [Y] is visible from 31 Dec [Y] 23:56 until 3 Jan [Y+1] 23:56, so at a
     * given instant at most one yearly window is active. We check the current year and
     * the previous one to cover the January tail.
     */
    fun visibleYear(now: Instant, zone: ZoneId = JakartaZone): Int? {
        val today: LocalDate = now.atZone(zone).toLocalDate()
        val candidates = listOf(today.year, today.year - 1)
        return candidates.firstOrNull { isVisible(now, it, zone) }
    }

    /** Milliseconds until the next unlock (0 when a window is open). */
    fun millisUntilNextOpen(now: Instant, zone: ZoneId = JakartaZone): Long {
        if (visibleYear(now, zone) != null) return 0L
        val year = now.atZone(zone).year
        val thisYearOpen = yearlyWindow(year, zone).opensAt
        val next = if (now.isBefore(thisYearOpen)) thisYearOpen else yearlyWindow(year + 1, zone).opensAt
        return next.toEpochMilli() - now.toEpochMilli()
    }

    /** Milliseconds until the currently open window closes (0 when nothing is open). */
    fun millisUntilClose(now: Instant, zone: ZoneId = JakartaZone): Long {
        val year = visibleYear(now, zone) ?: return 0L
        return yearlyWindow(year, zone).closesAt.toEpochMilli() - now.toEpochMilli()
    }

    /** Human copy for the entry card, derived from the clock instead of hardcoded dates. */
    fun availabilityLabel(now: Instant, zone: ZoneId = JakartaZone): String? {
        val year = visibleYear(now, zone) ?: return null
        val window = yearlyWindow(year, zone)
        val closeDate = window.closesAt.atZone(zone).toLocalDate()
        return "Tersedia sampai ${closeDate.dayOfMonth}/${closeDate.monthValue} 23:56 WIB"
    }
}
