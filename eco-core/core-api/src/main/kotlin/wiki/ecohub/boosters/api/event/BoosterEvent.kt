package wiki.ecohub.boosters.api.event

import wiki.ecohub.boosters.api.booster.Booster

/** Implemented by every Boosters event. */
interface BoosterEvent {
    /** The booster the event is about. */
    val booster: Booster
}
