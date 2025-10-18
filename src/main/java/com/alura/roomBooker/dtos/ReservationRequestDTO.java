package com.alura.roomBooker.dtos;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public record ReservationRequestDTO(
    @NotNull(message = "User ID is required")
    Long userId,
    
    @NotNull(message = "Room ID is required")
    Long roomId,
    
    @NotNull(message = "Start date is required")
    LocalDateTime reservationStart,
    
    @NotNull(message = "End date is required")
    LocalDateTime reservationEnd
) {}
