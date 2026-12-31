package wiki.ecohub.boosters.boosters.model

/** What an activation does, and how long the resulting booster lasts in ticks. */
class ActivationPlan(
    val outcome: ActivationOutcome,
    val durationTicks: Long
) {
    companion object {
        private const val TICKS_PER_SECOND = 20L

        /**
         * Merging with an active booster takes priority over queueing behind one in the same category.
         *
         * @param durationTicks The booster's own duration.
         * @param mergeSecondsLeft Seconds left on the active booster this one merges into, if any.
         * @param isBlocked Whether an active booster shares its category.
         * @param queueMergeTicks Ticks of the last queued booster this one merges into, or -1;
         * only asked for when the booster is blocked.
         */
        fun decide(
            durationTicks: Int,
            mergeSecondsLeft: Int?,
            isBlocked: Boolean,
            queueMergeTicks: () -> Int
        ): ActivationPlan {
            val queued = if (mergeSecondsLeft == null && isBlocked) queueMergeTicks() else 0

            return when {
                mergeSecondsLeft != null -> ActivationPlan(
                    ActivationOutcome.MERGE,
                    durationTicks + mergeSecondsLeft * TICKS_PER_SECOND
                )

                !isBlocked -> ActivationPlan(ActivationOutcome.ACTIVATE, durationTicks.toLong())
                queued > 0 -> ActivationPlan(ActivationOutcome.QUEUE_MERGE, durationTicks.toLong() + queued)
                else -> ActivationPlan(ActivationOutcome.QUEUE, durationTicks.toLong())
            }
        }
    }
}

enum class ActivationOutcome {
    ACTIVATE,
    MERGE,
    QUEUE,
    QUEUE_MERGE
}
