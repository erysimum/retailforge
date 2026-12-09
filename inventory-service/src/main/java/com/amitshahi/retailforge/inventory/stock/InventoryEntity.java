package com.amitshahi.retailforge.inventory.stock;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "inventory")
class InventoryEntity {
    @Id
    private String sku;

    @Column(nullable = false)
    private int available;

    @Column(nullable = false)
    private int reserved;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected InventoryEntity() {
        // for JPA
    }

    String getSku() {
        return sku;
    }

    int getAvailable() {
        return available;
    }

    int getReserved() {
        return reserved;
    }
}
