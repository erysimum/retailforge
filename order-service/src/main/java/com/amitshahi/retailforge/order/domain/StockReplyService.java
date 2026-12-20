package com.amitshahi.retailforge.order.domain;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
public class StockReplyService {

    private final OrderRepository orderRepository;
    private final OrderEventRepository orderEventRepository;
    private final ProcessedEvents processedEvents;
    private final ObjectMapper objectMapper;

    StockReplyService(
            OrderRepository orderRepository,
            OrderEventRepository orderEventRepository,
            ProcessedEvents processedEvents,
            ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.orderEventRepository = orderEventRepository;
        this.processedEvents = processedEvents;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void stockReserved(String eventId, String orderNumber) {
        Optional<OrderEntity> found = claimAndFind(eventId, "STOCK_RESERVED", orderNumber);
        if (found.isEmpty()) {
            return;
        }
        OrderEntity order = found.get();

        order.markReadyToShip(); // AWAITING_STOCK → READY_TO_SHIP

        String replyEventId = UUID.randomUUID().toString();
        saveEvent(
                replyEventId,
                OrderEventType.ORDER_READY_TO_SHIP,
                order,
                new OrderReadyToShipEvent(
                        replyEventId,
                        orderNumber,
                        order.getCustomer().name(),
                        order.getCustomer().email(),
                        LocalDateTime.now()));
        log.info("Order {} -> READY_TO_SHIP (stock reserved)", orderNumber);
    }

    @Transactional
    public void stockRejected(String eventId, String orderNumber, String reason) {
        Optional<OrderEntity> found = claimAndFind(eventId, "STOCK_REJECTED", orderNumber);
        if (found.isEmpty()) {
            return;
        }
        OrderEntity order = found.get();

        order.cancel(); // AWAITING_STOCK → CANCELLED

        String replyEventId = UUID.randomUUID().toString();
        saveEvent(
                replyEventId,
                OrderEventType.ORDER_CANCELLED,
                order,
                new OrderCancelledEvent(
                        replyEventId,
                        orderNumber,
                        order.getCustomer().name(),
                        order.getCustomer().email(),
                        reason,
                        LocalDateTime.now()));
        log.info("Order {} -> CANCELLED ({})", orderNumber, reason);
    }

    /** Idempotency claim + find the order + check it's still waiting for stock. Empty = nothing to do. */
    private Optional<OrderEntity> claimAndFind(String eventId, String eventType, String orderNumber) {
        if (!processedEvents.claim(eventId, eventType)) {
            log.info("Duplicate {} {} for order {}; skipping", eventType, eventId, orderNumber);
            return Optional.empty();
        }
        Optional<OrderEntity> found = orderRepository.findByOrderNumber(orderNumber);
        if (found.isEmpty()) {
            log.warn("{} for unknown order {}; ignoring", eventType, orderNumber);
            return Optional.empty();
        }
        if (found.get().getStatus() != OrderStatus.AWAITING_STOCK) {
            log.warn(
                    "{} for order {} which is {}, not AWAITING_STOCK; ignoring",
                    eventType,
                    orderNumber,
                    found.get().getStatus());
            return Optional.empty();
        }
        return found;
    }

    private void saveEvent(String eventId, OrderEventType type, OrderEntity order, Object payload) {
        String json = objectMapper.writeValueAsString(payload);
        orderEventRepository.save(new OrderEventEntity(eventId, type, order.getOrderNumber(), json));
    }
}
