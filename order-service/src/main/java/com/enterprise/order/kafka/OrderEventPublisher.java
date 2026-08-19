package com.enterprise.order.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class OrderEventPublisher {

    private final KafkaTemplate<String, Map<String, Object>> kafkaTemplate;

    public OrderEventPublisher(KafkaTemplate<String, Map<String, Object>> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishOrderCreated(String orderNumber, BigDecimal totalAmount) {
        Map<String, Object> payload = new HashMap<String, Object>();
        payload.put("eventId", UUID.randomUUID().toString());
        payload.put("orderNumber", orderNumber);
        payload.put("totalAmount", totalAmount);
        payload.put("eventType", "ORDER_CREATED");
        kafkaTemplate.send("orders.events", orderNumber, payload);
    }
}
