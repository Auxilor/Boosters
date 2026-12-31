package wiki.ecohub.boosters.boosters.ui

import wiki.ecohub.boosters.api.booster.ActivationResult

/** The lang message for an activation result, or null when nothing is said. */
internal val ActivationResult.langKey: String?
    get() = when (this) {
        ActivationResult.ACTIVATED -> "activated-booster"
        ActivationResult.QUEUED -> "queued-booster"
        ActivationResult.MERGED -> "merged-booster"
        ActivationResult.DENIED_CONDITIONS -> "denied-conditions"
        ActivationResult.INSUFFICIENT_AMOUNT -> "dont-have"
        ActivationResult.CANCELLED -> null
    }
