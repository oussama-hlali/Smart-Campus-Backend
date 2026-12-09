package com.smartcampus.notification.kafka;

import com.smartcampus.notification.entity.Notification;
import com.smartcampus.notification.repository.NotificationRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Communication ASYNCHRONE : consomme les messages publiés par
 * campus-service (reservation-topic) et cafeteria-service (order-topic).
 */
@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private final NotificationRepository notificationRepository;

    public NotificationListener(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @KafkaListener(topics = {"reservation-topic", "order-topic"})
    public void onMessage(ConsumerRecord<String, String> record) {
        log.info("Message Kafka reçu [{}] : {}", record.topic(), record.value());
        notificationRepository.save(
                new Notification(null, record.topic(), record.value(), LocalDateTime.now()));
    }
}
