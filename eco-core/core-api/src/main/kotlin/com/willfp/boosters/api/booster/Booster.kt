package com.willfp.boosters.api.booster

interface Booster {
    val id: String

    val name: String

    /** Boosters sharing a category cannot be active together; later ones queue. */
    val category: String?

    /** How long one activation lasts, in ticks. */
    val duration: Int
}
