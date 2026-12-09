package com.amitshahi.retailforge.inventory.stock;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String sku, int available, int requested) {
        super("Cannot reserve %d of %s: only %d available".formatted(requested, sku, available));
    }
}
