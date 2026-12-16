package com.amitshahi.retailforge.inventory.outbox;

import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class InventoryOutbox {

    private final InventoryEventRepository repository;
    private final JsonMapper jsonMapper;

    InventoryOutbox(InventoryEventRepository repository, JsonMapper jsonMapper) {
        this.repository = repository;
        this.jsonMapper = jsonMapper;
    }

    /** Saves an event as PENDING. Must be called inside the caller's transaction. */
    public void save(String eventId, InventoryEventType type, String orderNumber, Object payload) {
        String json = jsonMapper.writeValueAsString(payload);
        repository.save(new InventoryEventEntity(eventId, type, orderNumber, json));
    }
}
