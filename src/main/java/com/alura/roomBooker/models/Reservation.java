package com.alura.roomBooker.models;

import java.time.LocalDateTime;

import com.alura.roomBooker.enums.ReservationStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reservations")
@Getter
@NoArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Room room;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    private LocalDateTime reservationStart;

    private LocalDateTime reservationEnd;

    public Reservation(User user, Room room, LocalDateTime reservationStart, LocalDateTime reservationEnd) {

        if (reservationEnd.isBefore(reservationStart)) {
            throw new IllegalArgumentException("Reservation end time must be after start time.");
        }

        this.user = user;
        this.room = room;
        this.status = ReservationStatus.ACTIVE;
        this.reservationStart = reservationStart;
        this.reservationEnd = reservationEnd;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    public boolean isActive() {
        return this.status == ReservationStatus.ACTIVE;
    }

}
