package com.alura.roomBooker.models;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Room room;

    private LocalDateTime reservationStart;

    private LocalDateTime reservationEnd;

    public Reservation(User user, Room room, LocalDateTime reservationStart, LocalDateTime reservationEnd) {

        if (reservationEnd.isBefore(reservationStart)) {
            throw new IllegalArgumentException("Reservation end time must be after start time.");
        }

        this.user = user;
        this.room = room;
        this.reservationStart = reservationStart;
        this.reservationEnd = reservationEnd;
    }

}
