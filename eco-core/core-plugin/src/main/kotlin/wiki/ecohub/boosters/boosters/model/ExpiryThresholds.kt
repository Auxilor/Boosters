package wiki.ecohub.boosters.boosters.model

/**
 * Detects remaining time crossing a warning threshold downwards, so raising the remaining time
 * (an increment) re-arms the thresholds and never warns by itself.
 */
object ExpiryThresholds {
    fun crossed(previousTicks: Int, currentTicks: Int, thresholds: List<Int>): Boolean =
        thresholds.any { previousTicks > it && currentTicks <= it }
}
