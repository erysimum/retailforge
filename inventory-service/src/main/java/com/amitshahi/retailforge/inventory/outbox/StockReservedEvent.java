package com.amitshahi.retailforge.inventory.outbox;

import java.time.Instant;

public record StockReservedEvent(String eventId, String orderNumber, Instant createdAt) {}
