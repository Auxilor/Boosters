package com.willfp.boosters.boosters.service.expiry

import com.willfp.boosters.api.event.BoosterExpireEvent
import com.willfp.boosters.api.event.BoosterExpireEvent.Reason
import com.willfp.boosters.boosters.service.Booster
import com.willfp.boosters.core.event.EventDispatcher

/** Fires [BoosterExpireEvent] for each booster that ends. */
class ExpiryEvents(private val events: EventDispatcher) : ExpiryListener {
    override fun onExpired(booster: Booster, reason: Reason) {
        events.dispatch(BoosterExpireEvent(booster, reason))
    }
}
