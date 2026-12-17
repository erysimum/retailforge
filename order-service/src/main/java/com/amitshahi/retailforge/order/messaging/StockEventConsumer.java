package com.amitshahi.retailforge.order.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
class StockEventConsumer {

    private final JsonMapper jsonMapper;

    StockEventConsumer(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "${order.stock-queue}")
    public void onStockEvent(String message, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey) {
        switch (routingKey) {
            case StockRoutingKeys.STOCK_RESERVED -> {
                StockReservedEvent event = jsonMapper.readValue(message, StockReservedEvent.class);
                log.info("Received STOCK_RESERVED for order {} (eventId={})", event.orderNumber(), event.eventId());
            }
            case StockRoutingKeys.STOCK_REJECTED -> {
                StockRejectedEvent event = jsonMapper.readValue(message, StockRejectedEvent.class);
                log.info(
                        "Received STOCK_REJECTED for order {}: {} ({}) (eventId={})",
                        event.orderNumber(),
                        event.reason(),
                        event.detail(),
                        event.eventId());
            }
            default -> throw new IllegalArgumentException("Unknown routing key: " + routingKey);
        }
    }
}
