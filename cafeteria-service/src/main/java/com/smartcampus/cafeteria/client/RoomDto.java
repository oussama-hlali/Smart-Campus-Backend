package com.smartcampus.cafeteria.client;

/** Les champs d'une salle renvoyés par campus-service. */
public record RoomDto(Long id, String name, String building, int capacity) {
}
