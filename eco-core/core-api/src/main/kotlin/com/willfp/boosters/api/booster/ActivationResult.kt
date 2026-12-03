package com.willfp.boosters.api.booster

enum class ActivationResult(val langString: String) {
    ACTIVATED("activated-booster"),
    QUEUED("queued-booster"),
    MERGED("merged-booster"),
    DENIED_CONDITIONS("denied-conditions"),
    INSUFFICIENT_AMOUNT("dont-have")
}
