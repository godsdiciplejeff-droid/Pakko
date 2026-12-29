package com.example.pakko.ui.util

import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/** Display helpers for timestamps and delivery estimates. `now` is injectable for previews/tests. */
object TimeFormat {

    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE

    /** "Just now", "14m ago", "2h ago", "Yesterday", "Dec 28". */
    fun relative(timestamp: Long, now: Long = System.currentTimeMillis()): String {
        val diff = now - timestamp
        return when {
            diff < MINUTE -> "Just now"
            diff < HOUR -> "${diff / MINUTE}m ago"
            isSameDay(timestamp, now) -> "${diff / HOUR}h ago"
            dayDiff(timestamp, now) == 1 -> "Yesterday"
            else -> pattern("MMM d").format(Date(timestamp))
        }
    }

    /** "2:18 PM" for today, otherwise "Dec 27, 6:12 PM". */
    fun clockOrDate(timestamp: Long, now: Long = System.currentTimeMillis()): String =
        if (isSameDay(timestamp, now)) time(timestamp) else "${pattern("MMM d").format(Date(timestamp))}, ${time(timestamp)}"

    fun time(timestamp: Long): String = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(timestamp))

    fun shortDate(timestamp: Long): String = pattern("MMM d").format(Date(timestamp))

    fun monthYear(timestamp: Long): String = pattern("MMMM yyyy").format(Date(timestamp))

    /** Compact ETA for list rows: "Arriving by 5:30 PM", "Est. tomorrow", "Est. Dec 30". */
    fun etaShort(eta: Long, now: Long = System.currentTimeMillis()): String = when (dayDiff(now, eta)) {
        in Int.MIN_VALUE..-1 -> "Was due ${shortDate(eta)}"
        0 -> "Arriving by ${time(eta)}"
        1 -> "Est. tomorrow"
        else -> "Est. ${shortDate(eta)}"
    }

    /** Two-line hero headline: "Arriving today" / "by 5:30 PM". */
    fun etaHeadline(eta: Long, now: Long = System.currentTimeMillis()): Pair<String, String> = when (dayDiff(now, eta)) {
        0 -> "Arriving today" to "by ${time(eta)}"
        1 -> "Arriving tomorrow" to "by ${time(eta)}"
        else -> "Arriving ${pattern("EEE, MMM d").format(Date(eta))}" to "by ${time(eta)}"
    }

    /** "Today", "Yesterday", or a date header like "Mon, Dec 22". */
    fun dayHeader(timestamp: Long, now: Long = System.currentTimeMillis()): String = when (dayDiff(timestamp, now)) {
        0 -> "Today"
        1 -> "Yesterday"
        else -> pattern("EEE, MMM d").format(Date(timestamp))
    }

    fun isSameDay(a: Long, b: Long): Boolean = dayDiff(a, b) == 0

    /** Whole calendar days from [from] to [to] (positive when [to] is later). */
    fun dayDiff(from: Long, to: Long): Int {
        val a = startOfDay(from)
        val b = startOfDay(to)
        return ((b - a).toDouble() / (24 * HOUR)).roundToInt() // rounding absorbs DST shifts
    }

    private fun startOfDay(t: Long): Long = Calendar.getInstance().apply {
        timeInMillis = t
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun pattern(p: String) = SimpleDateFormat(p, Locale.getDefault())
}
