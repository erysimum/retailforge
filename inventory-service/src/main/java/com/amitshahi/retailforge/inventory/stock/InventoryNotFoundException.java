package com.amitshahi.retailforge.inventory.stock;

public class InventoryNotFoundException extends RuntimeException {
    public InventoryNotFoundException(String sku) {
        super("No inventory found for SKU " + sku);
    }
}
