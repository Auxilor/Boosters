package wiki.ecohub.boosters.boosters.service.expiry

import wiki.ecohub.boosters.api.event.BoosterExpireEvent
import wiki.ecohub.boosters.api.event.BoosterExpireEvent.Reason
import wiki.ecohub.boosters.boosters.service.Booster
import wiki.ecohub.boosters.core.event.EventDispatcher

/** Fires [BoosterExpireEvent] for each booster that ends. */
class ExpiryEvents(private val events: EventDispatcher) : ExpiryListener {
    override fun onExpired(booster: Booster, reason: Reason) {
        events.dispatch(BoosterExpireEvent(booster, reason))
    }
}
