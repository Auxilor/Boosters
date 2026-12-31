package wiki.ecohub.boosters.boosters.service.expiry

import wiki.ecohub.boosters.api.event.BoosterExpireEvent.Reason
import wiki.ecohub.boosters.boosters.integration.BoosterSettings
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.boosters.service.activation.ActivationService
import wiki.ecohub.boosters.boosters.service.activation.BoosterEffectRunner
import wiki.ecohub.boosters.boosters.service.queue.BoosterQueueService
import wiki.ecohub.boosters.boosters.service.state.BoosterStateStore

/** Ends boosters, when their time runs out or when cancelled, and starts the next queued one. */
class ExpiryService(
    private val state: BoosterStateStore,
    private val queue: BoosterQueueService,
    private val activation: ActivationService,
    private val effects: BoosterEffectRunner,
    private val settings: BoosterSettings,
    private val listeners: List<ExpiryListener>
) {
    private val warnings = ExpiryWarningTracker(
        ticksLeft = { state.secondsLeft(it) * TICKS_PER_SECOND },
        thresholds = { settings.expiryWarningIntervals },
        warn = { booster -> listeners.forEach { it.onWarning(booster) } }
    )

    fun clearWarnings() {
        warnings.clear()
    }

    fun tick(boosters: Collection<Booster>): Unit = synchronized(state.lock) {
        for (booster in boosters) {
            if (state.activeOf(booster) == null) {
                continue
            }

            if (state.secondsLeft(booster) > 0) {
                warnings.tick(booster)
            } else if (settings.isAuthority) {
                expire(booster, silent = false, Reason.EXPIRED)
                activateNext(booster)
            }
        }
    }

    fun cancelAll(silent: Boolean): Unit = synchronized(state.lock) {
        for (active in state.activeBoosters()) {
            expire(active.booster, silent, Reason.CANCELLED)
        }

        queue.clear()
    }

    /** @return False when no active booster has [id]. */
    fun cancelBooster(id: String, silent: Boolean): Boolean = synchronized(state.lock) {
        val target = state.activeBoosters().firstOrNull { it.booster.id.equals(id, ignoreCase = true) }
            ?: return false

        expire(target.booster, silent, Reason.CANCELLED)
        activateNext(target.booster)
        return true
    }

    /** @return False when no active booster is in [category]. */
    fun cancelCategory(category: String, silent: Boolean): Boolean = synchronized(state.lock) {
        val targets = state.activeBoosters().filter { it.booster.category.equals(category, ignoreCase = true) }

        if (targets.isEmpty()) {
            return false
        }

        for (target in targets) {
            expire(target.booster, silent, Reason.CANCELLED)
        }

        queue.clearCategory(category)
        return true
    }

    private fun expire(booster: Booster, silent: Boolean, reason: Reason) {
        if (!silent) {
            effects.runExpiry(booster, settings.expireSound)
        }

        warnings.remove(booster)
        state.expire(booster)
        listeners.forEach { it.onExpired(booster, reason) }
    }

    private fun activateNext(previous: Booster) {
        activation.activateQueued(queue.pop(previous) ?: return)
    }

    private companion object {
        const val TICKS_PER_SECOND = 20
    }
}

/** Told about warnings as a booster nears its end, and about the end itself, after its state is cleared. */
interface ExpiryListener {
    fun onWarning(booster: Booster) {}

    fun onExpired(booster: Booster, reason: Reason)
}
