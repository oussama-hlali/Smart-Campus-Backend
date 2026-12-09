package com.smartcampus.notification.controller;

import com.smartcampus.notification.entity.Notification;
import com.smartcampus.notification.repository.NotificationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // Liste de toutes les notifications reçues via Kafka
    @GetMapping
    public List<Notification> getAll() {
        return notificationRepository.findAll();
    }

    // Vider les notifications (ADMIN)
    @DeleteMapping
    public ResponseEntity<Void> deleteAll() {
        notificationRepository.deleteAll();
        return ResponseEntity.noContent().build();
    }
}
