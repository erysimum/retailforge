package com.amitshahi.retailforge.inventory.outbox;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface InventoryEventRepository extends JpaRepository<InventoryEventEntity, Long> {
    List<InventoryEventEntity> findTop50ByPublicationStatusOrderByCreatedAtAsc(PublicationStatus status);
}
