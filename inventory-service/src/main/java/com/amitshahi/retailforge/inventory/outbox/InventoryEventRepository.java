package com.amitshahi.retailforge.inventory.outbox;

import org.springframework.data.jpa.repository.JpaRepository;

interface InventoryEventRepository extends JpaRepository<InventoryEventEntity, Long> {}
