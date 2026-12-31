package wiki.ecohub.boosters.boosters.model

/** What decides whether two boosters merge into one, or block each other by category. */
class BoosterGrouping(
    val id: String,
    val category: String?,
    val mergeTag: String?
) {
    fun canMergeWith(other: BoosterGrouping): Boolean = other.id == id || sharesMergeTagWith(other)

    fun sharesCategoryWith(other: BoosterGrouping): Boolean =
        category != null && other.category != null && category == other.category

    private fun sharesMergeTagWith(other: BoosterGrouping): Boolean =
        mergeTag != null && other.mergeTag != null && mergeTag == other.mergeTag
}
