package com.smartcampus.cafeteria.service;

import com.smartcampus.cafeteria.entity.MenuItem;
import com.smartcampus.cafeteria.entity.Order;
import com.smartcampus.cafeteria.repository.MenuItemRepository;
import com.smartcampus.cafeteria.repository.OrderRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    public static final String TOPIC = "order-topic";

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final RoomCheckService roomCheckService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OrderService(OrderRepository orderRepository,
                        MenuItemRepository menuItemRepository,
                        RoomCheckService roomCheckService,
                        KafkaTemplate<String, String> kafkaTemplate) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
        this.roomCheckService = roomCheckService;
        this.kafkaTemplate = kafkaTemplate;
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Order create(Order order) {
        MenuItem item = menuItemRepository.findById(order.getMenuItemId()).orElse(null);
        if (item == null) {
            return null;
        }

        // 1) Appel SYNCHRONE (Feign + Circuit Breaker) vers campus-service
        String roomName = roomCheckService.getRoomName(order.getRoomId());

        order.setId(null);
        order.setItemName(item.getName());
        order.setTotalPrice(item.getPrice() * order.getQuantity());
        if (roomName != null) {
            order.setRoomName(roomName);
            order.setStatus("CONFIRMEE");
        } else {
            order.setRoomName("Inconnue (campus-service indisponible)");
            order.setStatus("EN_ATTENTE");
        }
        Order saved = orderRepository.save(order);

        // 2) Message ASYNCHRONE (Kafka) vers notification-service
        String message = "Commande #" + saved.getId() + " (" + saved.getStatus() + ") : "
                + saved.getQuantity() + " x " + saved.getItemName()
                + " pour " + saved.getCustomer()
                + ", livraison salle " + saved.getRoomName();
        kafkaTemplate.send(TOPIC, message);

        return saved;
    }
}
