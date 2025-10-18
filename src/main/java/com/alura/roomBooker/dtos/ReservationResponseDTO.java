package com.alura.roomBooker.dtos;

import java.time.LocalDateTime;

import com.alura.roomBooker.enums.ReservationStatus;

public record ReservationResponseDTO(
    Long id,
    Long userId,
    String userEmail,
    String roomName,
    LocalDateTime reservationStart,
    LocalDateTime reservationEnd,
    ReservationStatus status
) {}
