package com.alura.roomBooker.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alura.roomBooker.models.Room;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    Boolean existsByNameAndIdNot(String name, Long id);

}
