package com.enterprise.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic orderTopic() {
        return TopicBuilder.name("orders.events").partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic orderDlqTopic() {
        return TopicBuilder.name("orders.events.dlq").partitions(3).replicas(1).build();
    }
}
