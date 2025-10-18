package com.alura.roomBooker.controllers;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alura.roomBooker.dtos.ReservationRequestDTO;
import com.alura.roomBooker.dtos.ReservationResponseDTO;
import com.alura.roomBooker.models.Reservation;
import com.alura.roomBooker.models.Room;
import com.alura.roomBooker.models.User;
import com.alura.roomBooker.services.ReservationService;
import com.alura.roomBooker.services.RoomService;
import com.alura.roomBooker.services.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/reservations")
@Tag(name = "Reservations", description = "Reservation management operations")
public class ReservationController {

    private final ReservationService reservationService;
    private final UserService userService;
    private final RoomService roomService;

    public ReservationController(
            ReservationService reservationService,
            UserService userService,
            RoomService roomService) {
        this.reservationService = reservationService;
        this.userService = userService;
        this.roomService = roomService;
    }

    @GetMapping
    public ResponseEntity<Page<ReservationResponseDTO>> listAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Reservation> reservations = reservationService.getAllReservations(page, size);
        Page<ReservationResponseDTO> response = reservations.map(this::toResponseDTO);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponseDTO> findById(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        return ResponseEntity.ok(toResponseDTO(reservation));
    }

    @PostMapping
    public ResponseEntity<ReservationResponseDTO> create(@Valid @RequestBody ReservationRequestDTO dto) {
        Reservation reservation = toEntity(dto);
        Reservation savedReservation = reservationService.createReservation(reservation);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponseDTO(savedReservation));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequestDTO dto) {
        Reservation reservation = toEntity(dto);
        Reservation updatedReservation = reservationService.updateReservation(id, reservation);
        return ResponseEntity.ok(toResponseDTO(updatedReservation));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    private Reservation toEntity(ReservationRequestDTO dto) {
        User user = userService.getUserById(dto.userId());
        Room room = roomService.getRoomById(dto.roomId());
        return new Reservation(user, room, dto.reservationStart(), dto.reservationEnd());
    }

    private ReservationResponseDTO toResponseDTO(Reservation reservation) {
        return new ReservationResponseDTO(
            reservation.getId(),
            reservation.getUser().getId(),
            reservation.getUser().getEmail(),
            reservation.getRoom().getName(),
            reservation.getReservationStart(),
            reservation.getReservationEnd(),
            reservation.getStatus()
        );
    }
}
