package com.amitshahi.retailforge.inventory.outbox;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
class InventoryOutboxRelay {

    private final InventoryEventRepository repository;
    private final InventoryEventPublisher publisher;

    InventoryOutboxRelay(InventoryEventRepository repository, InventoryEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional
    public void publishPending() {
        for (InventoryEventEntity event :
                repository.findTop50ByPublicationStatusOrderByCreatedAtAsc(PublicationStatus.PENDING)) {
            try {
                publisher.publish(event);
                event.markAsPublished();
                log.info(
                        "Published {} for order {} (eventId={})",
                        event.getEventType(),
                        event.getOrderNumber(),
                        event.getEventId());
            } catch (RuntimeException e) {
                log.error("Failed to publish event {}; will retry next run", event.getEventId(), e);
                break; // broker probably down: stop this batch instead of timing out on every row
            }
        }
    }
}
