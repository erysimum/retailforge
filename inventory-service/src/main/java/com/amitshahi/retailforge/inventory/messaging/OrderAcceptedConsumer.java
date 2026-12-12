package com.amitshahi.retailforge.inventory.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderAcceptedConsumer {
    private final JsonMapper jsonMapper;

    @RabbitListener(queues = "${inventory.queue}")
    public void onOrderAccepted(String message) {
        OrderAcceptedEvent event = jsonMapper.readValue(message, OrderAcceptedEvent.class);
        log.info(
                "Received ORDER_ACCEPTED: order={}, items={}, eventId={}",
                event.orderNumber(),
                event.items(),
                event.eventId());
    }
}
