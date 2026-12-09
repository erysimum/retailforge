package com.amitshahi.retailforge.inventory.stock;

import org.springframework.data.jpa.repository.JpaRepository;

interface InventoryRepository extends JpaRepository<InventoryEntity, String> {}
