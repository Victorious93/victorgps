package com.victorious.gps.domain

/**
 * Optional auto-stop timer (ROADMAP G2), so a forgotten mock does not keep faking the location system-wide.
 * Pure Kotlin so it can be unit-tested.
 */
object AutoStop {
    /** Choices offered in the UI, in minutes. 0 means off. */
    val OPTIONS: List<Int> = listOf(0, 15, 30, 60)

    const val DEFAULT_MINUTES = 0

    /** Clamp a stored value to one of [OPTIONS]; anything unknown becomes off. */
    fun sanitize(minutes: Int): Int = if (minutes in OPTIONS) minutes else DEFAULT_MINUTES

    /** The option after [minutes], wrapping round to off. */
    fun next(minutes: Int): Int {
        val i = OPTIONS.indexOf(sanitize(minutes))
        return OPTIONS[(i + 1) % OPTIONS.size]
    }

    /** Wall-clock time (ms) at which a mock started at [startMs] stops, or null when the timer is off. */
    fun deadline(startMs: Long, minutes: Int): Long? {
        val m = sanitize(minutes)
        return if (m == 0) null else startMs + m * 60_000L
    }

    /** True once [nowMs] has reached [deadlineMs]. A null deadline never expires. */
    fun isExpired(nowMs: Long, deadlineMs: Long?): Boolean = deadlineMs != null && nowMs >= deadlineMs

    /** Whole minutes left, rounded up, for display. Null when there is no deadline. */
    fun minutesLeft(nowMs: Long, deadlineMs: Long?): Long? {
        if (deadlineMs == null) return null
        val ms = (deadlineMs - nowMs).coerceAtLeast(0)
        return (ms + 59_999) / 60_000
    }

    fun label(minutes: Int): String = sanitize(minutes).let { if (it == 0) "Off" else "$it min" }
}
