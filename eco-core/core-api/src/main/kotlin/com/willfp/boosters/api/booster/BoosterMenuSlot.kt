package com.willfp.boosters.api.booster

/** Where and how a booster shows in the boosters menu. */
data class BoosterMenuSlot(
    /** The item lookup string. */
    val item: String,
    /** Unformatted; `%amount%` is the viewer's amount. */
    val lore: List<String>,
    val row: Int,
    val column: Int,
    val page: Int
)
