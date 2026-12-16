package com.amitshahi.retailforge.inventory.outbox;

import java.time.Instant;

public record StockRejectedEvent(String eventId, String orderNumber, String reason, String detail, Instant createdAt) {}
