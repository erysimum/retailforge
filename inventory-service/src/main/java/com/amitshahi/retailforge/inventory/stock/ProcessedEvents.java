package com.amitshahi.retailforge.inventory.stock;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ProcessedEvents {
    private final JdbcTemplate jdbcTemplate;

    ProcessedEvents(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** Returns true if this is the first time we see the event (claimed), false if it's a duplicate. */
    boolean claim(String eventId, String eventType) {
        int inserted = jdbcTemplate.update(
                "INSERT INTO processed_events (event_id, event_type) VALUES (?, ?) ON CONFLICT (event_id) DO NOTHING",
                eventId,
                eventType);
        return inserted == 1;
    }
}
