package com.amitshahi.retailforge.inventory.stock;

public record InventoryResponse(String sku, int available, int reserved) {}
