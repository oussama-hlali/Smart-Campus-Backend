package com.smartcampus.cafeteria;

import com.smartcampus.cafeteria.entity.MenuItem;
import com.smartcampus.cafeteria.repository.MenuItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

/**
 * Service Cafétéria : menu et commandes livrées en salle.
 */
@SpringBootApplication
@EnableFeignClients   // active les clients Feign (appel vers campus-service)
public class CafeteriaServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CafeteriaServiceApplication.class, args);
    }

    // Menu de démonstration
    @Bean
    CommandLineRunner initData(MenuItemRepository menuItemRepository) {
        return args -> {
            menuItemRepository.save(new MenuItem(null, "Sandwich thon", "Sandwich", 4.5));
            menuItemRepository.save(new MenuItem(null, "Pizza margherita", "Plat", 8.0));
            menuItemRepository.save(new MenuItem(null, "Café", "Boisson", 1.5));
            menuItemRepository.save(new MenuItem(null, "Jus d'orange", "Boisson", 3.0));
        };
    }
}
