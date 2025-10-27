package com.alura.roomBooker.services;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alura.roomBooker.exceptions.ResourceNotFoundException;
import com.alura.roomBooker.models.Reservation;
import com.alura.roomBooker.repositories.ReservationRepository;

@Service
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public ReservationService(ReservationRepository reservationRepository, RoomService roomService) {
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", reservationId));
        reservation.cancel();
        reservationRepository.save(reservation);

    }

    public Page<Reservation> getAllReservations(int page, int size) {
        var pageable = PageRequest.of(page, size);
        var reservationsPage = reservationRepository.findAll(pageable);
        return reservationsPage;
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    @Transactional
    public Reservation createReservation(Reservation reservation) {

        var room = reservation.getRoom();

        if (room.isInactive()) {
            throw new IllegalArgumentException("Room is inactive");
        }

        if (hasConflictingReservation(room.getId(), reservation.getReservationStart(),
                reservation.getReservationEnd())) {
            throw new IllegalArgumentException("Conflicting reservation exists");
        }

        reservationRepository.save(reservation);
        return reservation;
    }

    @Transactional
    public Reservation updateReservation(Long reservationId, Reservation updatedReservation) {
        Reservation existingReservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        var room = updatedReservation.getRoom();

        if (room.isInactive()) {
            throw new IllegalArgumentException("Room is inactive");
        }

        if (hasConflictingReservation(room.getId(),
                updatedReservation.getReservationStart(),
                updatedReservation.getReservationEnd())) {
            throw new IllegalArgumentException("Conflicting reservation exists");
        }

        existingReservation = updatedReservation;
        reservationRepository.save(existingReservation);
        return existingReservation;
    }

    private Boolean hasConflictingReservation(Long roomId, LocalDateTime start, LocalDateTime end) {
        return reservationRepository.existsByRoomAndTimeOverlap(roomId, start, end);
    }

}
