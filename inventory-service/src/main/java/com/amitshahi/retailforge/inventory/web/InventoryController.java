package com.amitshahi.retailforge.inventory.web;

import com.amitshahi.retailforge.inventory.stock.InventoryResponse;
import com.amitshahi.retailforge.inventory.stock.InventoryService;
import com.amitshahi.retailforge.inventory.stock.ReserveRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{sku}")
    InventoryResponse getBySku(@PathVariable("sku") String sku) {
        return inventoryService.getBySku(sku);
    }

    @PostMapping("/{sku}/reserve")
    InventoryResponse reserve(@PathVariable("sku") String sku, @Valid @RequestBody ReserveRequest request) {
        return inventoryService.reserve(sku, request.quantity());
    }
}
