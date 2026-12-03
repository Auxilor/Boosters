package com.willfp.boosters.api.booster

import com.willfp.boosters.api.event.BoosterActivateEvent

enum class ActivationResult {
    ACTIVATED,
    QUEUED,
    MERGED,
    DENIED_CONDITIONS,
    INSUFFICIENT_AMOUNT,

    /** A [BoosterActivateEvent] listener cancelled it. */
    CANCELLED
}
