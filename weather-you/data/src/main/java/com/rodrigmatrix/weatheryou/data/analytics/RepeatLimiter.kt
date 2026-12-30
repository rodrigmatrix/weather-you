package com.rodrigmatrix.weatheryou.data.analytics

/** Lets each key through once per interval, so a burst of the same failure counts as one. */
internal class RepeatLimiter(
    private val intervalMillis: Long,
    private val now: () -> Long = System::currentTimeMillis,
) {

    private val lastAllowed = mutableMapOf<String, Long>()

    @Synchronized
    fun allows(key: String): Boolean {
        val time = now()
        val last = lastAllowed[key]
        if (last != null && time - last in 0 until intervalMillis) return false
        lastAllowed[key] = time
        return true
    }
}
