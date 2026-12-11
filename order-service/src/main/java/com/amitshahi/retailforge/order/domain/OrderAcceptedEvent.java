package com.amitshahi.retailforge.order.domain;

import java.time.LocalDateTime;
import java.util.List;

public record OrderAcceptedEvent(String eventId, String orderNumber, List<Item> items, LocalDateTime createdAt) {
    public record Item(String code, int quantity) {}
}
