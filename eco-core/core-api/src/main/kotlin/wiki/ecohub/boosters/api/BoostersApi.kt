package wiki.ecohub.boosters.api

import wiki.ecohub.boosters.api.booster.ActiveBoostersManager
import wiki.ecohub.boosters.api.booster.BoostersManager
import wiki.ecohub.boosters.api.booster.PlayerBoostersManager
import org.bukkit.Bukkit

/** The Boosters API, registered with Bukkit's services manager while Boosters is enabled. */
interface BoostersApi {
    /** Every booster, what players own, and activating them. */
    val boosters: BoostersManager

    /** What each player owns, and their settings. */
    val players: PlayerBoostersManager

    /** What is running now: time left, who activated it, cancelling, and the queue. */
    val active: ActiveBoostersManager

    /** Looks up the registered API. */
    companion object {
        /**
         * Gets the API from Bukkit's services manager.
         *
         * @return The API.
         * @throws IllegalStateException When Boosters is not enabled.
         */
        @JvmStatic
        fun get(): BoostersApi =
            Bukkit.getServicesManager().load(BoostersApi::class.java) ?: error("Boosters is not enabled")
    }
}
