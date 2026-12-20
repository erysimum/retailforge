package com.amitshahi.retailforge.order.messaging;

import java.time.Instant;

record StockRejectedEvent(String eventId, String orderNumber, String reason, String detail, Instant createdAt) {}
