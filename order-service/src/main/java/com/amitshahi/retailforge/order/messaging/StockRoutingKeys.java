package com.amitshahi.retailforge.order.messaging;

/** Routing keys published by inventory-service. Must match inventory's InventoryEventType. */
public final class StockRoutingKeys {

    public static final String STOCK_RESERVED = "stock.reserved";
    public static final String STOCK_REJECTED = "stock.rejected";

    private StockRoutingKeys() {}
}
