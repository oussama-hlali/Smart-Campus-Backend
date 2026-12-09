package com.smartcampus.cafeteria.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Communication SYNCHRONE avec Feign.
 * "campus-service" est le nom dans Eureka : pas besoin de connaître l'adresse IP.
 */
@FeignClient(name = "campus-service")
public interface CampusClient {

    @GetMapping("/api/rooms/{id}")
    RoomDto getRoomById(@PathVariable("id") Long id);
}
