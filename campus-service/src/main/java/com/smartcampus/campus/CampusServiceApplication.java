package com.smartcampus.campus;

import com.smartcampus.campus.entity.Room;
import com.smartcampus.campus.repository.RoomRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Service Campus : gestion des salles et des réservations.
 */
@SpringBootApplication
public class CampusServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusServiceApplication.class, args);
    }

    // Quelques salles de démonstration au démarrage
    @Bean
    CommandLineRunner initData(RoomRepository roomRepository) {
        return args -> {
            roomRepository.save(new Room(null, "A101", "Bloc A", 40));
            roomRepository.save(new Room(null, "Labo Info B202", "Bloc B", 25));
            roomRepository.save(new Room(null, "Amphi 1", "Bloc C", 300));
        };
    }
}
