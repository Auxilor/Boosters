package com.willfp.boosters.api.event

import com.willfp.boosters.api.booster.Booster

/** Implemented by every Boosters event. */
interface BoosterEvent {
    val booster: Booster
}
