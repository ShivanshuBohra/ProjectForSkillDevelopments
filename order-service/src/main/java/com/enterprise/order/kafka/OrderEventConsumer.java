package com.enterprise.order.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();
    private final KafkaTemplate<String, Map<String, Object>> kafkaTemplate;

    public OrderEventConsumer(KafkaTemplate<String, Map<String, Object>> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = "orders.events", groupId = "order-service-group")
    public void consume(Map<String, Object> event) {
        String eventId = String.valueOf(event.get("eventId"));
        if (!processedEventIds.add(eventId)) {
            log.info("Skipping duplicate eventId={}", eventId);
            return;
        }
        try {
            log.info("Consumed event={}", event);
        } catch (Exception ex) {
            kafkaTemplate.send("orders.events.dlq", String.valueOf(event.get("orderNumber")), event);
        }
    }
}
