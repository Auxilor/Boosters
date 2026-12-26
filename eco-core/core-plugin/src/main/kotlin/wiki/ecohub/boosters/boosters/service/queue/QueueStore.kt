package wiki.ecohub.boosters.boosters.service.queue

import wiki.ecohub.boosters.boosters.model.QueueEntry
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.core.persistence.BoosterDataKeys
import wiki.ecohub.config.emptyConfig
import wiki.ecohub.data.profile.ServerProfile
import java.util.logging.Logger

/** Reads and writes the queue, stored server-wide as one config of category to entry list. */
class QueueStore(
    private val dataKeys: BoosterDataKeys,
    private val findBooster: (String) -> Booster?,
    private val logger: Logger
) {
    /** Entries that no longer parse, or name a removed booster, are left out. */
    fun read(): Map<String, MutableList<QueuedBooster>> {
        val config = ServerProfile.load().read(dataKeys.queue)

        return config.getKeys(false).associateWith { category ->
            config.getStrings(category).mapNotNull { decode(it) }.toMutableList()
        }
    }

    fun write(queue: Map<String, List<QueuedBooster>>) {
        val config = emptyConfig()

        for ((category, boosters) in queue) {
            config[category] = boosters.map { QueueEntry.encode(it.booster.id, it.duration, it.activator) }
        }

        ServerProfile.load().write(dataKeys.queue, config)
    }

    /** Drops the cached value so the next read sees what other servers wrote. */
    fun refresh() {
        val profile = ServerProfile.load()
        profile.invalidate(dataKeys.queue)
        profile.read(dataKeys.queue)
    }

    private fun decode(raw: String): QueuedBooster? {
        val entry = QueueEntry.decode(raw)
        val booster = entry?.let { findBooster(it.boosterId) }
        val duration = entry?.duration
        val activator = entry?.activator

        val problem = when {
            entry == null -> "Skipping malformed queue entry"
            booster == null -> null
            duration == null -> "Skipping queue entry with invalid duration"
            activator == null -> "Skipping queue entry with invalid UUID"
            else -> null
        }

        problem?.let { logger.warning("$it: $raw") }

        return if (booster != null && duration != null && activator != null) {
            QueuedBooster(booster, duration, activator)
        } else {
            null
        }
    }
}
