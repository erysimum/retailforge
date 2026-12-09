package com.amitshahi.retailforge.inventory.web;

import com.amitshahi.retailforge.inventory.stock.InventoryResponse;
import com.amitshahi.retailforge.inventory.stock.InventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
