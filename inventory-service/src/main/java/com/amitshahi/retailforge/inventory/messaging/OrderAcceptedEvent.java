package com.amitshahi.retailforge.inventory.messaging;

import java.time.LocalDateTime;
import java.util.List;

record OrderAcceptedEvent(String eventId, String orderNumber, List<Item> items, LocalDateTime createdAt) {

    record Item(String code, int quantity) {}
}
