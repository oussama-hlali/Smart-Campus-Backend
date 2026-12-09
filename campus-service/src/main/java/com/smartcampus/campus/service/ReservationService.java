package com.smartcampus.campus.service;

import com.smartcampus.campus.entity.Reservation;
import com.smartcampus.campus.entity.Room;
import com.smartcampus.campus.repository.ReservationRepository;
import com.smartcampus.campus.repository.RoomRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    public static final String TOPIC = "reservation-topic";

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public ReservationService(ReservationRepository reservationRepository,
                              RoomRepository roomRepository,
                              KafkaTemplate<String, String> kafkaTemplate) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    public Reservation create(Reservation reservation) {
        Room room = roomRepository.findById(reservation.getRoomId()).orElse(null);
        if (room == null) {
            return null;
        }
        reservation.setId(null);
        reservation.setRoomName(room.getName());
        Reservation saved = reservationRepository.save(reservation);

        // Communication ASYNCHRONE : on publie un message dans Kafka.
        // Le notification-service le recevra quand il sera disponible.
        String message = "Nouvelle réservation #" + saved.getId()
                + " : salle " + saved.getRoomName()
                + " le " + saved.getDate()
                + " par " + saved.getStudentName();
        kafkaTemplate.send(TOPIC, message);

        return saved;
    }
}
