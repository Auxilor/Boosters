package wiki.ecohub.boosters.api.booster

/** Where and how a booster shows in the boosters menu. */
data class BoosterMenuSlot(
    /** The item lookup string. */
    val item: String,
    /** Unformatted; `%amount%` is the viewer's amount. */
    val lore: List<String>,
    /** The row, from 1. */
    val row: Int,
    /** The column, from 1. */
    val column: Int,
    /** The menu page, from 1. */
    val page: Int
)
