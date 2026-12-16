package com.amitshahi.retailforge.inventory.outbox;

public enum InventoryEventType {
    STOCK_RESERVED("stock.reserved"),
    STOCK_REJECTED("stock.rejected");

    private final String routingKey;

    InventoryEventType(String routingKey) {
        this.routingKey = routingKey;
    }

    public String routingKey() {
        return routingKey;
    }
}
