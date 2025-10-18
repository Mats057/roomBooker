package com.alura.roomBooker.controllers;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alura.roomBooker.dtos.RoomRequestDTO;
import com.alura.roomBooker.dtos.RoomResponseDTO;
import com.alura.roomBooker.models.Room;
import com.alura.roomBooker.services.RoomService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/rooms")
@Tag(name = "Rooms", description = "Room management operations")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public ResponseEntity<Page<RoomResponseDTO>> listAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Room> rooms = roomService.getAllRooms(page, size);
        Page<RoomResponseDTO> response = rooms.map(this::toResponseDTO);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomResponseDTO> findById(@PathVariable Long id) {
        Room room = roomService.getRoomById(id);
        return ResponseEntity.ok(toResponseDTO(room));
    }

    @PostMapping
    public ResponseEntity<RoomResponseDTO> create(@Valid @RequestBody RoomRequestDTO dto) {
        Room room = toEntity(dto);
        Room savedRoom = roomService.createRoom(room);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponseDTO(savedRoom));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoomResponseDTO> update(
            @PathVariable Long id, 
            @Valid @RequestBody RoomRequestDTO dto) {
        Room room = toEntity(dto);
        Room updatedRoom = roomService.updateRoom(id, room);
        return ResponseEntity.ok(toResponseDTO(updatedRoom));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        roomService.deactivateRoom(id);
        return ResponseEntity.noContent().build();
    }

    private Room toEntity(RoomRequestDTO dto) {
        return new Room(dto.name(), dto.capacity());
    }

    private RoomResponseDTO toResponseDTO(Room room) {
        return new RoomResponseDTO(
            room.getId(),
            room.getName(),
            room.getCapacity(),
            room.getInactive()
        );
    }
}
