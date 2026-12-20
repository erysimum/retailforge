package com.amitshahi.retailforge.order.config;

import com.amitshahi.retailforge.order.messaging.StockRoutingKeys;
import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class RabbitMQConfig {
    private final String exchangeName;

    RabbitMQConfig(@Value("${order.events.exchange}") String exchangeName) {
        this.exchangeName = exchangeName;
    }

    @Bean
    DirectExchange orderExchange() {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    DirectExchange inventoryExchange(@Value("${inventory.events.exchange}") String inventoryExchangeName) {
        return new DirectExchange(inventoryExchangeName, true, false); // "make sure inventory's sorting desk exists"
    }

    @Bean
    Queue orderStockQueue(@Value("${order.stock-queue}") String queueName) {
        return QueueBuilder.durable(queueName).build(); // 📬 order-service's own mailbox
    }

    @Bean
    Binding stockReservedBinding(
            Queue orderStockQueue, @Qualifier("inventoryExchange") DirectExchange inventoryExchange) {
        return BindingBuilder.bind(orderStockQueue).to(inventoryExchange).with(StockRoutingKeys.STOCK_RESERVED);
    }

    @Bean
    Binding stockRejectedBinding(
            Queue orderStockQueue, @Qualifier("inventoryExchange") DirectExchange inventoryExchange) {
        return BindingBuilder.bind(orderStockQueue).to(inventoryExchange).with(StockRoutingKeys.STOCK_REJECTED);
    }
}
