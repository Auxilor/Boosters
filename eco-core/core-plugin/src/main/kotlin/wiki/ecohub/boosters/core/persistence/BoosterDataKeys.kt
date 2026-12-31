package wiki.ecohub.boosters.core.persistence

import wiki.ecohub.config.Config
import wiki.ecohub.config.emptyConfig
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/**
 * Every persistent data key the plugin writes, created in one place.
 *
 * Creating a key registers it with eco, so the shared keys are created on first use rather
 * than when the plugin is constructed.
 */
class BoosterDataKeys(private val plugin: EcoPlugin) {
    /** If a player sees booster boss bars, saved as 1 or 0. */
    val bossBarVisible: PersistentDataKey<Int> by lazy {
        PersistentDataKey(plugin.namespacedKeyFactory.create("bossbar-visible"), PersistentDataKeyType.INT, 1)
    }

    val queue: PersistentDataKey<Config> by lazy {
        PersistentDataKey(
            plugin.namespacedKeyFactory.create("booster-queue"),
            PersistentDataKeyType.CONFIG,
            emptyConfig()
        )
    }

    fun forBooster(id: String) = BoosterKeys(
        owned = PersistentDataKey(plugin.namespacedKeyFactory.create(id), PersistentDataKeyType.INT, 0),
        active = PersistentDataKey(
            plugin.namespacedKeyFactory.create("${id}_active"),
            PersistentDataKeyType.STRING,
            ""
        ),
        expiryTime = PersistentDataKey(
            plugin.namespacedKeyFactory.create("${id}_expiry_time"),
            PersistentDataKeyType.DOUBLE,
            0.0
        ),
        totalDuration = PersistentDataKey(
            plugin.namespacedKeyFactory.create("${id}_total_duration"),
            PersistentDataKeyType.DOUBLE,
            0.0
        ),
        incrementer = PersistentDataKey(
            plugin.namespacedKeyFactory.create("${id}_incrementer"),
            PersistentDataKeyType.STRING,
            ""
        )
    )
}
