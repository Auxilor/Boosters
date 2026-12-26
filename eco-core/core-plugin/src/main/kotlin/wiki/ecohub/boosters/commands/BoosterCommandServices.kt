package wiki.ecohub.boosters.commands

import wiki.ecohub.boosters.boosters.service.ActiveBoosterService
import wiki.ecohub.boosters.boosters.service.BoosterService
import wiki.ecohub.boosters.boosters.service.PlayerBoosterService
import wiki.ecohub.boosters.boosters.service.activation.ActivationService

/** The services the /boosters subcommands use. */
internal class BoosterCommandServices(
    val boosters: BoosterService,
    val players: PlayerBoosterService,
    val active: ActiveBoosterService,
    val activation: ActivationService
)
