package wiki.ecohub.boosters.boosters.service.expiry

import wiki.ecohub.boosters.boosters.model.ExpiryThresholds
import wiki.ecohub.boosters.boosters.service.Booster
import java.util.concurrent.ConcurrentHashMap

/**
 * Tracks remaining time per active booster and warns as it crosses each configured threshold.
 * The first observation of a booster only seeds its state.
 */
class ExpiryWarningTracker(
    private val ticksLeft: (Booster) -> Int,
    private val thresholds: () -> List<Int>,
    private val warn: (Booster) -> Unit
) {
    private val lastTicksLeft = ConcurrentHashMap<Booster, Int>()

    fun tick(booster: Booster) {
        val current = ticksLeft(booster)
        val previous = lastTicksLeft.put(booster, current)

        if (!booster.rules.expiryWarningEnabled || previous == null) {
            return
        }

        if (ExpiryThresholds.crossed(previousTicks = previous, currentTicks = current, thresholds = thresholds())) {
            warn(booster)
        }
    }

    fun remove(booster: Booster) {
        lastTicksLeft.remove(booster)
    }

    fun clear() {
        lastTicksLeft.clear()
    }
}
