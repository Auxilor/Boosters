package wiki.ecohub.boosters.core.persistence

import wiki.ecohub.data.PersistentDataKey

/** The keys one booster stores: how many each player owns, and its server-wide active state. */
class BoosterKeys(
    val owned: PersistentDataKey<Int>,
    val active: PersistentDataKey<String>,
    val expiryTime: PersistentDataKey<Double>,
    val totalDuration: PersistentDataKey<Double>,
    val incrementer: PersistentDataKey<String>
)
