package wiki.ecohub.boosters.boosters.service

import wiki.ecohub.boosters.boosters.model.ActivationOutcome
import wiki.ecohub.rules.chain.Chain

/** The effects a booster runs at each step, once per player in its audience and once globally. */
class BoosterChains(
    val activation: ChainPair,
    val queue: ChainPair,
    val expiry: ChainPair,
    val increment: ChainPair,
    val queueIncrement: ChainPair
) {
    fun forOutcome(outcome: ActivationOutcome): ChainPair = when (outcome) {
        ActivationOutcome.ACTIVATE -> activation
        ActivationOutcome.MERGE -> increment
        ActivationOutcome.QUEUE -> queue
        ActivationOutcome.QUEUE_MERGE -> queueIncrement
    }
}

class ChainPair(
    val perPlayer: Chain?,
    /** Runs once with no player attached, so player-scoped effects do nothing here. */
    val global: Chain?
)
