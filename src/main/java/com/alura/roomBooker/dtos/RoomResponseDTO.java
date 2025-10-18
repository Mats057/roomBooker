package com.alura.roomBooker.dtos;

public record RoomResponseDTO(
    Long id,
    String name,
    Integer capacity,
    Boolean inactive
) {}
