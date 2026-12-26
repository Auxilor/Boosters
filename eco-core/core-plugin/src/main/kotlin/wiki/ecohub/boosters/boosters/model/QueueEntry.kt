package wiki.ecohub.boosters.boosters.model

import java.util.UUID

/**
 * One stored queue entry, `<booster>__<duration>__<activator uuid>`. A null [duration] or
 * [activator] means that part did not parse.
 */
class QueueEntry(
    val boosterId: String,
    val duration: Int?,
    val activator: UUID?
) {
    companion object {
        /** The activator stored for boosters the console queued. */
        val CONSOLE: UUID = UUID.fromString("00000fff-0000-0000-0000-000000000000")

        private const val SEPARATOR = "__"

        fun encode(boosterId: String, duration: Int, activator: UUID): String =
            "$boosterId$SEPARATOR$duration$SEPARATOR$activator"

        /** @return The entry, or null when it has no booster id at all. */
        fun decode(entry: String): QueueEntry? {
            val withoutActivator = entry.substringBeforeLast(SEPARATOR, missingDelimiterValue = "")
            val boosterId = withoutActivator.substringBeforeLast(SEPARATOR, missingDelimiterValue = "")

            if (boosterId.isEmpty()) {
                return null
            }

            return QueueEntry(
                boosterId,
                withoutActivator.substringAfterLast(SEPARATOR).toIntOrNull(),
                runCatching { UUID.fromString(entry.substringAfterLast(SEPARATOR)) }.getOrNull()
            )
        }
    }
}
