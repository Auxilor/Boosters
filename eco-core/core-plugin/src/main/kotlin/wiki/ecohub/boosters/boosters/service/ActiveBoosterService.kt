package wiki.ecohub.boosters.boosters.service

import wiki.ecohub.boosters.api.booster.ActiveBoostersManager
import wiki.ecohub.boosters.api.booster.Booster as BoosterApi
import wiki.ecohub.boosters.boosters.service.expiry.ExpiryService
import wiki.ecohub.boosters.boosters.service.queue.BoosterQueueService
import wiki.ecohub.boosters.boosters.service.queue.QueuedBooster
import wiki.ecohub.boosters.boosters.service.state.BoosterStateStore
import org.bukkit.OfflinePlayer

/** The API view of running boosters. */
class ActiveBoosterService(
    private val state: BoosterStateStore,
    private val expiry: ExpiryService,
    private val queue: BoosterQueueService,
    private val resolve: (BoosterApi) -> Booster
) : ActiveBoostersManager {
    override fun getActiveBoosters(): Collection<Booster> = state.activeBoosters().map { it.booster }

    override fun isActive(booster: BoosterApi): Boolean = state.activeOf(resolve(booster)) != null

    override fun getSecondsRemaining(booster: BoosterApi): Int {
        val resolved = resolve(booster)
        return if (state.activeOf(resolved) == null) 0 else state.secondsLeft(resolved)
    }

    override fun getProgress(booster: BoosterApi): Double = state.progress(resolve(booster))

    override fun addTime(booster: BoosterApi, ticks: Int): Boolean {
        val resolved = resolve(booster)
        val active = state.activeOf(resolved) != null
        if (active) {
            state.increase(resolved, ticks)
        }
        return active
    }

    override fun getActivator(booster: BoosterApi): OfflinePlayer? = state.activeOf(resolve(booster))?.player

    override fun cancel(booster: BoosterApi, silent: Boolean): Boolean = expiry.cancelBooster(booster.id, silent)

    override fun cancelAll(silent: Boolean) {
        expiry.cancelAll(silent)
    }

    override fun cancelCategory(category: String, silent: Boolean): Boolean =
        expiry.cancelCategory(category, silent)

    override fun getQueue(category: String): List<QueuedBooster> = queue.queued(category)
}
