package com.willfp.boosters.core.api

import com.willfp.boosters.api.BoostersApi
import com.willfp.boosters.api.booster.ActiveBoostersManager
import com.willfp.boosters.api.booster.BoostersManager
import com.willfp.boosters.api.booster.PlayerBoostersManager

/** The API, as registered with the services manager. */
class BoostersServices(
    override val boosters: BoostersManager,
    override val players: PlayerBoostersManager,
    override val active: ActiveBoostersManager
) : BoostersApi
