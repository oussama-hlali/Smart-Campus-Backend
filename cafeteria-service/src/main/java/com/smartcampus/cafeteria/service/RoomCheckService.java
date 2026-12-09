package com.smartcampus.cafeteria.service;

import com.smartcampus.cafeteria.client.CampusClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Appel de campus-service protégé par un CIRCUIT BREAKER (Resilience4j).
 * Réglages (seuils, délais...) : voir cafeteria-service.yml dans le Config Server.
 */
@Service
public class RoomCheckService {

    private static final Logger log = LoggerFactory.getLogger(RoomCheckService.class);

    private final CampusClient campusClient;

    public RoomCheckService(CampusClient campusClient) {
        this.campusClient = campusClient;
    }

    /** Renvoie le nom de la salle, ou null si campus-service ne répond pas. */
    @CircuitBreaker(name = "campusService", fallbackMethod = "roomFallback")
    public String getRoomName(Long roomId) {
        return campusClient.getRoomById(roomId).name();
    }

    // FALLBACK : appelé quand campus-service est en panne ou que le circuit est ouvert
    public String roomFallback(Long roomId, Throwable error) {
        log.warn("campus-service indisponible ({}), la commande sera mise EN_ATTENTE",
                error.getClass().getSimpleName());
        return null;
    }
}
