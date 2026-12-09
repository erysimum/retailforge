package com.amitshahi.retailforge.inventory.stock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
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
}
