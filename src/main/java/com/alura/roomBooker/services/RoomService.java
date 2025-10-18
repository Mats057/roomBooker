package com.alura.roomBooker.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.alura.roomBooker.models.Room;
import com.alura.roomBooker.repositories.RoomRepository;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public Page<Room> getAllRooms(int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return roomRepository.findAll(pageable);
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow();
    }

    public Room createRoom(Room room) {
        return roomRepository.save(room);
    }

    public Room updateRoom(Long id, Room updatedRoom) {
        Room existingRoom = getRoomById(id);

        if(roomRepository.existsByNameAndIdNot(updatedRoom.getName(), id)) {
            throw new IllegalArgumentException("Room name already in use");
        }

        existingRoom.changeName(updatedRoom.getName());
        existingRoom.changeCapacity(updatedRoom.getCapacity());
        
        return roomRepository.save(existingRoom);
    }

    public void deactivateRoom(Long id) {
        Room room = getRoomById(id);
        room.deactivate();
        roomRepository.save(room);
    }

}
