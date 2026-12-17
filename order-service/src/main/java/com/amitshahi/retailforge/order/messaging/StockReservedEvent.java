package com.amitshahi.retailforge.order.messaging;

import java.time.Instant;

record StockReservedEvent(String eventId, String orderNumber, Instant createdAt) {}
