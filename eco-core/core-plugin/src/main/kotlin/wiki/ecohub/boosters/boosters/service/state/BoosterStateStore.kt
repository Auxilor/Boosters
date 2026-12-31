package wiki.ecohub.boosters.boosters.service.state

import wiki.ecohub.boosters.boosters.model.BoosterClock
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.data.profile.ServerProfile
import java.util.UUID
import java.util.logging.Logger

/**
 * Server-wide booster state: the stored expiry, duration and activator of each booster, and the
 * in-memory set of active boosters built from it.
 */
class BoosterStateStore(private val logger: Logger) {
    /** Guards check-then-act sequences on booster state, which run on several region threads on Folia. */
    val lock = Any()

    @Volatile
    private var active: Set<ActivatedBooster> = emptySet()

    fun activeBoosters(): Set<ActivatedBooster> = active.toSet()

    fun activeOf(booster: Booster): ActivatedBooster? {
        val profile = ServerProfile.load()
        val activeKey = profile.read(booster.keys.active)

        if (activeKey == CONSOLE) {
            return ActivatedBooster(booster, null)
        }

        val uuid = activeKey.takeIf { it.isNotEmpty() }?.let { runCatching { UUID.fromString(it) }.getOrNull() }

        if (uuid == null && activeKey.isNotEmpty()) {
            logger.warning("Booster ${booster.id} has invalid active data '$activeKey', clearing it")
            profile.write(booster.keys.active, "")
        }

        return uuid?.let { ActivatedBooster(booster, it) }
    }

    fun secondsLeft(booster: Booster): Int {
        val expiry = ServerProfile.load().read(booster.keys.expiryTime)
        val now = System.currentTimeMillis()
        return if (expiry < now || activeOf(booster) == null) 0 else BoosterClock.secondsLeft(expiry, now)
    }

    fun progress(booster: Booster): Double {
        if (activeOf(booster) == null) {
            return 0.0
        }

        val profile = ServerProfile.load()
        return BoosterClock.progress(
            expiryMillis = profile.read(booster.keys.expiryTime),
            totalMillis = profile.read(booster.keys.totalDuration),
            nowMillis = System.currentTimeMillis()
        )
    }

    fun incrementer(booster: Booster): String = ServerProfile.load().read(booster.keys.incrementer)

    fun activate(activated: ActivatedBooster, durationTicks: Int? = null) {
        val booster = activated.booster
        val profile = ServerProfile.load()
        val durationMillis = (durationTicks ?: booster.duration).toDouble() * MILLIS_PER_TICK

        profile.write(booster.keys.expiryTime, durationMillis + System.currentTimeMillis())
        profile.write(booster.keys.totalDuration, durationMillis)
        profile.write(booster.keys.active, activated.uuid?.toString() ?: CONSOLE)
        profile.write(booster.keys.incrementer, "")

        synchronized(lock) {
            active = active + activated
        }
    }

    fun increase(booster: Booster, extraTicks: Int = booster.duration, incrementer: String? = null) {
        val profile = ServerProfile.load()

        if (incrementer != null) {
            profile.write(booster.keys.incrementer, incrementer)
        }
        val extraTime = extraTicks.toDouble() * MILLIS_PER_TICK

        val currentExpiry = profile.read(booster.keys.expiryTime)
        val newExpiry = currentExpiry.coerceAtLeast(System.currentTimeMillis().toDouble()) + extraTime

        val currentTotalDuration = profile.read(booster.keys.totalDuration)
        val fallbackTotalDuration = (currentExpiry - System.currentTimeMillis()).coerceAtLeast(0.0)
        val baseDuration = if (currentTotalDuration > 0) currentTotalDuration else fallbackTotalDuration

        profile.write(booster.keys.totalDuration, baseDuration + extraTime)
        profile.write(booster.keys.expiryTime, newExpiry)
    }

    fun expire(booster: Booster) {
        synchronized(lock) {
            active = active.filterNot { it.booster == booster }.toSet()
        }

        val profile = ServerProfile.load()
        profile.write(booster.keys.active, "")
        profile.write(booster.keys.expiryTime, 0.0)
        profile.write(booster.keys.totalDuration, 0.0)
    }

    /** Drops cached values so the next reads see what other servers wrote. */
    fun refresh(boosters: Collection<Booster>) {
        val profile = ServerProfile.load()

        for (booster in boosters) {
            val keys = with(booster.keys) { listOf(active, expiryTime, totalDuration, incrementer) }

            for (key in keys) {
                profile.invalidate(key)
                profile.read(key)
            }
        }
    }

    /** Rebuilt from scratch, so a reload replaces stale [Booster] instances with the reloaded ones. */
    fun scan(boosters: Collection<Booster>): Unit = synchronized(lock) {
        val profile = ServerProfile.load()
        val found = mutableSetOf<ActivatedBooster>()

        for (booster in boosters) {
            found += activeOf(booster) ?: continue

            if (profile.read(booster.keys.totalDuration) <= 0.0) {
                val remaining = (profile.read(booster.keys.expiryTime) - System.currentTimeMillis()).coerceAtLeast(0.0)
                profile.write(booster.keys.totalDuration, remaining)
            }
        }

        active = found
    }

    private companion object {
        const val MILLIS_PER_TICK = 50

        /** Stored as the activator of a booster the console activated. */
        const val CONSOLE = "null"
    }
}
