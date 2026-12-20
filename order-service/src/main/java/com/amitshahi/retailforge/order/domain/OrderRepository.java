package com.amitshahi.retailforge.order.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    List<OrderEntity> findTop50ByStatusOrderByCreatedAtAsc(OrderStatus status);

    Optional<OrderEntity> findByOrderNumber(String orderNumber);
}
