package com.amitshahi.retailforge.inventory.outbox;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class InventoryOutboxJob {

    private final InventoryOutboxRelay relay;

    InventoryOutboxJob(InventoryOutboxRelay relay) {
        this.relay = relay;
    }

    @Scheduled(cron = "${inventory.events.publish-cron}")
    @SchedulerLock(name = "inventoryPublishPendingEvents", lockAtMostFor = "PT1M", lockAtLeastFor = "PT4S")
    public void publishPendingEvents() {
        relay.publishPending();
    }
}
