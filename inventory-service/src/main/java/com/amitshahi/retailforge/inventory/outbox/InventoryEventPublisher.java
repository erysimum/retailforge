package com.amitshahi.retailforge.inventory.outbox;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
class InventoryEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    InventoryEventPublisher(RabbitTemplate rabbitTemplate, @Value("${inventory.events.exchange}") String exchange) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    void publish(InventoryEventEntity event) {
        CorrelationData correlationData = new CorrelationData(event.getEventId());

        rabbitTemplate.convertAndSend(exchange, event.getEventType().routingKey(), event.getPayload(), correlationData);

        try {
            CorrelationData.Confirm confirm = correlationData.getFuture().get(5, TimeUnit.SECONDS);
            if (!confirm.ack()) {
                throw new IllegalStateException(
                        "RabbitMQ did not ACK event " + event.getEventId() + ": " + confirm.reason());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for RabbitMQ confirm", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("Failed to confirm publish of event " + event.getEventId(), e);
        }
    }
}
