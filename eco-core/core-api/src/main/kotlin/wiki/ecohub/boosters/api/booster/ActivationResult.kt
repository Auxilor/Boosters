package wiki.ecohub.boosters.api.booster

import wiki.ecohub.boosters.api.event.BoosterActivateEvent

/** What activating a booster did. */
enum class ActivationResult {
    /** The booster became active. */
    ACTIVATED,
    /** The booster was queued behind an active booster in its category. */
    QUEUED,
    /** The booster's time was added to an active booster it merges with. */
    MERGED,
    /** The player does not meet the booster's `activation-conditions`. */
    DENIED_CONDITIONS,
    /** The player owns none of the booster. */
    INSUFFICIENT_AMOUNT,

    /** A [BoosterActivateEvent] listener cancelled it. */
    CANCELLED
}
