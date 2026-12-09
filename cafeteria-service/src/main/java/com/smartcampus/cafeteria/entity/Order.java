package com.smartcampus.cafeteria.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")   // "order" est un mot réservé en SQL
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long menuItemId;
    private String itemName;
    private int quantity;
    private double totalPrice;
    private Long roomId;       // salle de livraison
    private String roomName;   // récupéré depuis campus-service (Feign)
    private String customer;   // rempli depuis le token Keycloak
    private String status;     // CONFIRMEE ou EN_ATTENTE (si campus-service en panne)
}
