package com.amitshahi.retailforge.inventory.messaging;

import com.amitshahi.retailforge.inventory.stock.InventoryService;
import com.amitshahi.retailforge.inventory.stock.ReservationLine;
import com.amitshahi.retailforge.inventory.stock.ReservationOutcome;
import java.util.List;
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
    private final InventoryService inventoryService;

    @RabbitListener(queues = "${inventory.queue}")
    public void onOrderAccepted(String message) {
        OrderAcceptedEvent event = jsonMapper.readValue(message, OrderAcceptedEvent.class);
        log.info(
                "Received ORDER_ACCEPTED: order={}, items={}, eventId={}",
                event.orderNumber(),
                event.items(),
                event.eventId());

        List<ReservationLine> lines = event.items().stream()
                .map(item -> new ReservationLine(item.code(), item.quantity()))
                .toList();

        ReservationOutcome outcome = inventoryService.reserveForOrder(event.eventId(), event.orderNumber(), lines);
        log.info("ORDER_ACCEPTED {} for order {} → {}", event.eventId(), event.orderNumber(), outcome);
    }
}
