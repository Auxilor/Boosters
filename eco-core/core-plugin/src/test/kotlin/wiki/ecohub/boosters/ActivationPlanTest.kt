package wiki.ecohub.boosters

import wiki.ecohub.boosters.boosters.model.ActivationOutcome
import wiki.ecohub.boosters.boosters.model.ActivationPlan
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ActivationPlanTest {
    private val neverAsked: () -> Int = { error("queue was asked") }

    @Test
    fun `free booster activates`() {
        val plan = ActivationPlan.decide(
            durationTicks = 1200,
            mergeSecondsLeft = null,
            isBlocked = false,
            queueMergeTicks = neverAsked
        )

        assertEquals(ActivationOutcome.ACTIVATE, plan.outcome)
        assertEquals(1200L, plan.durationTicks)
    }

    @Test
    fun `merge adds time left`() {
        val plan = ActivationPlan.decide(
            durationTicks = 1200,
            mergeSecondsLeft = 30,
            isBlocked = true,
            queueMergeTicks = neverAsked
        )

        assertEquals(ActivationOutcome.MERGE, plan.outcome)
        assertEquals(1800L, plan.durationTicks)
    }

    @Test
    fun `blocked booster queues`() {
        val plan = ActivationPlan.decide(durationTicks = 1200, mergeSecondsLeft = null, isBlocked = true) { -1 }

        assertEquals(ActivationOutcome.QUEUE, plan.outcome)
        assertEquals(1200L, plan.durationTicks)
    }

    @Test
    fun `queue merge adds queued time`() {
        val plan = ActivationPlan.decide(durationTicks = 1200, mergeSecondsLeft = null, isBlocked = true) { 600 }

        assertEquals(ActivationOutcome.QUEUE_MERGE, plan.outcome)
        assertEquals(1800L, plan.durationTicks)
    }
}
