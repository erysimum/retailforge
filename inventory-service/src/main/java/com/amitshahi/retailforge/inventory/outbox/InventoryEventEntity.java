package com.amitshahi.retailforge.inventory.outbox;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "inventory_events")
class InventoryEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String eventId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InventoryEventType eventType;

    @Column(nullable = false)
    private String orderNumber;

    @Column(nullable = false, columnDefinition = "text")
    private String payload;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PublicationStatus publicationStatus;

    protected InventoryEventEntity() {
        // for JPA
    }

    InventoryEventEntity(String eventId, InventoryEventType eventType, String orderNumber, String payload) {
        this.eventId = Objects.requireNonNull(eventId);
        this.eventType = Objects.requireNonNull(eventType);
        this.orderNumber = Objects.requireNonNull(orderNumber);
        this.payload = Objects.requireNonNull(payload);
        this.createdAt = Instant.now();
        this.publicationStatus = PublicationStatus.PENDING;
    }

    String getEventId() {
        return eventId;
    }

    InventoryEventType getEventType() {
        return eventType;
    }

    String getOrderNumber() {
        return orderNumber;
    }

    String getPayload() {
        return payload;
    }

    void markAsPublished() {
        this.publicationStatus = PublicationStatus.PUBLISHED;
    }
}
