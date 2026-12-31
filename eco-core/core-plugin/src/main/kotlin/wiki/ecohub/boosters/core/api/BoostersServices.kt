package wiki.ecohub.boosters.core.api

import wiki.ecohub.boosters.api.BoostersApi
import wiki.ecohub.boosters.api.booster.ActiveBoostersManager
import wiki.ecohub.boosters.api.booster.BoostersManager
import wiki.ecohub.boosters.api.booster.PlayerBoostersManager

/** The API, as registered with the services manager. */
class BoostersServices(
    override val boosters: BoostersManager,
    override val players: PlayerBoostersManager,
    override val active: ActiveBoostersManager
) : BoostersApi
