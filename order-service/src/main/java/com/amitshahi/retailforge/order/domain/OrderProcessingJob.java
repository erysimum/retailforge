package com.amitshahi.retailforge.order.domain;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderProcessingJob {

    private final OrderRepository orderRepository;
    private final OrderProcessingService orderProcessingService;

    public OrderProcessingJob(OrderRepository orderRepository, OrderProcessingService orderProcessingService) {
        this.orderRepository = orderRepository;
        this.orderProcessingService = orderProcessingService;
    }

    @Scheduled(fixedDelayString = "${order.processing.fixed-delay}")
    @SchedulerLock(name = "processNewOrders", lockAtMostFor = "PT5M", lockAtLeastFor = "PT5S")
    public void processNewOrders() {
        List<OrderEntity> orders = orderRepository.findTop50ByStatusOrderByCreatedAtAsc(OrderStatus.NEW);

        for (OrderEntity order : orders) {
            try {
                orderProcessingService.process(order.getId());
            } catch (ObjectOptimisticLockingFailureException e) {
                log.warn(
                        "Order {} was changed by someone else while we processed it; skipped, will re-check next run",
                        order.getOrderNumber());

            } catch (RuntimeException e) {
                log.error("Failed to process order {}", order.getOrderNumber(), e);
            }
        }
    }
}
