package com.amitshahi.retailforge.inventory.stock;

public enum ReservationOutcome {
    RESERVED, // every item reserved
    REJECTED, // at least one item short → nothing reserved
    DUPLICATE // we already handled this event
}
