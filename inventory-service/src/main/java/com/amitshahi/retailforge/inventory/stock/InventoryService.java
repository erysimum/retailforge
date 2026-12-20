package com.amitshahi.retailforge.inventory.stock;

import com.amitshahi.retailforge.inventory.outbox.InventoryEventType;
import com.amitshahi.retailforge.inventory.outbox.InventoryOutbox;
import com.amitshahi.retailforge.inventory.outbox.StockRejectedEvent;
import com.amitshahi.retailforge.inventory.outbox.StockReservedEvent;
import java.time.Instant;
import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ProcessedEvents processedEvents;
    private final InventoryOutbox inventoryOutbox;

    InventoryService(
            InventoryRepository inventoryRepository,
            ProcessedEvents processedEvents,
            InventoryOutbox inventoryOutbox,
            InventoryOutbox inventoryOutbox1) {
        this.inventoryRepository = inventoryRepository;
        this.processedEvents = processedEvents;
        this.inventoryOutbox = inventoryOutbox1;
    }

    @Transactional(readOnly = true)
    public InventoryResponse getBySku(String sku) {
        InventoryEntity item = inventoryRepository.findById(sku).orElseThrow(() -> new InventoryNotFoundException(sku));
        return new InventoryResponse(item.getSku(), item.getAvailable(), item.getReserved());
    }

    @Transactional
    public InventoryResponse reserve(String sku, int quantity) {
        InventoryEntity item =
                inventoryRepository.findBySkuForUpdate(sku).orElseThrow(() -> new InventoryNotFoundException(sku));

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        item.reserve(quantity);
        return new InventoryResponse(item.getSku(), item.getAvailable(), item.getReserved());
    }

    @Transactional
    public ReservationOutcome reserveForOrder(String eventId, String orderNumber, List<ReservationLine> lines) {

        // 1. Idempotency: have we already handled this event?
        if (!processedEvents.claim(eventId, "ORDER_ACCEPTED")) {
            log.info("Duplicate ORDER_ACCEPTED {} for order {}; skipping", eventId, orderNumber);
            return ReservationOutcome.DUPLICATE;
        }

        // 2. What does the order want? A TreeMap keeps SKUs SORTED, and merges repeated SKUs.
        Map<String, Integer> wanted = new TreeMap<>();
        for (ReservationLine line : lines) {
            wanted.merge(line.sku(), line.quantity(), Integer::sum);
        }

        // 3. Lock every row (in sorted SKU order) and check them ALL before changing anything.
        List<InventoryEntity> lockedItems = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : wanted.entrySet()) {
            String sku = entry.getKey();
            int quantity = entry.getValue();

            Optional<InventoryEntity> item = inventoryRepository.findBySkuForUpdate(sku);
            if (item.isEmpty()) {
                log.warn("Order {} REJECTED: unknown SKU {}", orderNumber, sku);
                return reject(orderNumber, "UNKNOWN_PRODUCT", "unknown SKU " + sku);
            }
            if (item.get().getAvailable() < quantity) {
                log.info(
                        "Order {} REJECTED: {} wanted {}, only {} available",
                        orderNumber,
                        sku,
                        quantity,
                        item.get().getAvailable());
                return reject(
                        orderNumber,
                        "OUT_OF_STOCK",
                        sku + " wanted " + quantity + ", only " + item.get().getAvailable() + " available");
            }
            lockedItems.add(item.get());
        }

        // 4. Everything is available → reserve ALL of it.
        for (InventoryEntity item : lockedItems) {
            item.reserve(wanted.get(item.getSku()));
        }
        String replyEventId = UUID.randomUUID().toString();
        inventoryOutbox.save(
                replyEventId,
                InventoryEventType.STOCK_RESERVED,
                orderNumber,
                new StockReservedEvent(replyEventId, orderNumber, Instant.now()));
        log.info("Order {} RESERVED: {}", orderNumber, wanted);
        return ReservationOutcome.RESERVED;
    }

    private ReservationOutcome reject(String orderNumber, String reason, String detail) {
        String eventId = UUID.randomUUID().toString();
        inventoryOutbox.save(
                eventId,
                InventoryEventType.STOCK_REJECTED,
                orderNumber,
                new StockRejectedEvent(eventId, orderNumber, reason, detail, Instant.now()));
        log.info("Order {} REJECTED: {}", orderNumber, detail);
        return ReservationOutcome.REJECTED;
    }
}
