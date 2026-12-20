package com.amitshahi.retailforge.order.domain;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
class ProcessedEvents {

    private final JdbcTemplate jdbcTemplate;

    ProcessedEvents(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    boolean claim(String eventId, String eventType) {
        return jdbcTemplate.update(
                        "INSERT INTO processed_events (event_id, event_type) VALUES (?, ?) ON CONFLICT (event_id) DO NOTHING",
                        eventId,
                        eventType)
                == 1;
    }
}
