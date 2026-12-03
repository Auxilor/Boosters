package com.willfp.boosters.commands

import com.willfp.boosters.boosters.service.ActiveBoosterService
import com.willfp.boosters.boosters.service.BoosterService
import com.willfp.boosters.boosters.service.PlayerBoosterService
import com.willfp.boosters.boosters.service.activation.ActivationService

/** The services the /boosters subcommands use. */
internal class BoosterCommandServices(
    val boosters: BoosterService,
    val players: PlayerBoosterService,
    val active: ActiveBoosterService,
    val activation: ActivationService
)
