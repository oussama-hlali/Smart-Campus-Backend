package com.smartcampus.cafeteria.controller;

import com.smartcampus.cafeteria.entity.Order;
import com.smartcampus.cafeteria.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<Order> getAll() {
        return orderService.findAll();
    }

    /**
     * Passe une commande livrée dans une salle.
     * Body : { "menuItemId": 2, "quantity": 1, "roomId": 1 }
     */
    @PostMapping
    public ResponseEntity<Order> create(@RequestBody Order order, @AuthenticationPrincipal Jwt jwt) {
        order.setCustomer(jwt.getClaimAsString("preferred_username"));
        Order saved = orderService.create(order);
        if (saved == null) {
            return ResponseEntity.badRequest().build(); // article du menu introuvable
        }
        return ResponseEntity.ok(saved);
    }
}
