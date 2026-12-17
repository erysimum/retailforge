package com.amitshahi.retailforge.inventory.outbox;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class InventoryOutboxJob {

    private final InventoryOutboxRelay relay;

    InventoryOutboxJob(InventoryOutboxRelay relay) {
        this.relay = relay;
    }

    @Scheduled(cron = "${inventory.events.publish-cron}")
    public void publishPendingEvents() {
        relay.publishPending();
    }
}
