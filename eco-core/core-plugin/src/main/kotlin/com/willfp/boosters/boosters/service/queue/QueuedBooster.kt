package com.willfp.boosters.boosters.service.queue

import com.willfp.boosters.boosters.service.Booster
import java.util.UUID

/** A booster waiting for its category to free up; [duration] is in ticks. */
class QueuedBooster(
    val booster: Booster,
    val duration: Int,
    val activator: UUID
)
