package com.amitshahi.retailforge.inventory.stock;

import java.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ProcessedEvents processedEvents;

    InventoryService(InventoryRepository inventoryRepository, ProcessedEvents processedEvents) {
        this.inventoryRepository = inventoryRepository;
        this.processedEvents = processedEvents;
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
                return ReservationOutcome.REJECTED;
            }
            if (item.get().getAvailable() < quantity) {
                log.info(
                        "Order {} REJECTED: {} wanted {}, only {} available",
                        orderNumber,
                        sku,
                        quantity,
                        item.get().getAvailable());
                return ReservationOutcome.REJECTED;
            }
            lockedItems.add(item.get());
        }

        // 4. Everything is available → reserve ALL of it.
        for (InventoryEntity item : lockedItems) {
            item.reserve(wanted.get(item.getSku()));
        }
        log.info("Order {} RESERVED: {}", orderNumber, wanted);
        return ReservationOutcome.RESERVED;
    }
}
