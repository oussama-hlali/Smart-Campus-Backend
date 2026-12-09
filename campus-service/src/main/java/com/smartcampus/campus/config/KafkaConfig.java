package com.smartcampus.campus.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    // Crée automatiquement le topic Kafka au démarrage
    @Bean
    public NewTopic reservationTopic() {
        return TopicBuilder.name("reservation-topic").partitions(1).replicas(1).build();
    }
}
