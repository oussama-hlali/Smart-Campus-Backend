package com.smartcampus.campus.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Preuve que le client Config fonctionne : le message vient du Config Server.
 * Après modification du fichier, POST /actuator/refresh recharge la valeur.
 */
@RestController
@RefreshScope
public class InfoController {

    @Value("${campus.message}")
    private String message;

    @GetMapping("/api/campus/info")
    public Map<String, String> info() {
        return Map.of("service", "campus-service", "message", message);
    }
}
