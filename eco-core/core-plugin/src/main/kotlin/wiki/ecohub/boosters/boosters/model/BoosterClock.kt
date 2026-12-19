package wiki.ecohub.boosters.boosters.model

/** Time arithmetic on stored expiry and duration values, all in epoch or span milliseconds. */
object BoosterClock {
    private const val MILLIS_PER_SECOND = 1000
    private const val SECONDS_PER_MINUTE = 60
    private const val SECONDS_PER_HOUR = 3600

    fun secondsLeft(expiryMillis: Double, nowMillis: Long): Int =
        if (expiryMillis < nowMillis) 0 else ((expiryMillis - nowMillis) / MILLIS_PER_SECOND).toInt()

    fun progress(expiryMillis: Double, totalMillis: Double, nowMillis: Long): Double {
        val remaining = (expiryMillis - nowMillis).coerceAtLeast(0.0)
        return (remaining / totalMillis.coerceAtLeast(1.0)).coerceIn(minimumValue = 0.0, maximumValue = 1.0)
    }

    /** `hh:mm:ss`, with hours growing past two digits rather than wrapping. */
    fun formatHms(seconds: Int): String {
        if (seconds <= 0) {
            return "00:00:00"
        }

        val hours = seconds / SECONDS_PER_HOUR
        val minutes = seconds % SECONDS_PER_HOUR / SECONDS_PER_MINUTE
        val remainder = seconds % SECONDS_PER_MINUTE

        return "${pad(hours)}:${pad(minutes)}:${pad(remainder)}"
    }

    private fun pad(value: Int): String = value.toString().padStart(2, '0')
}
