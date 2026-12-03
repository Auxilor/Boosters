package com.willfp.boosters.boosters.service.queue

import com.willfp.boosters.api.booster.QueuedBooster as QueuedBoosterApi
import com.willfp.boosters.boosters.model.QueueEntry
import com.willfp.boosters.boosters.service.Booster
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import java.util.UUID

/** A booster waiting for its category to free up; [duration] is in ticks. */
class QueuedBooster(
    override val booster: Booster,
    val duration: Int,
    val activator: UUID
) : QueuedBoosterApi {
    override val durationTicks: Int
        get() = duration

    override val queuedBy: OfflinePlayer?
        get() = if (activator == QueueEntry.CONSOLE) null else Bukkit.getOfflinePlayer(activator)
}
