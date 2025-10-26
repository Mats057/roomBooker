package com.alura.roomBooker.services;

import java.util.NoSuchElementException;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import com.alura.roomBooker.models.Room;
import com.alura.roomBooker.repositories.RoomRepository;

@ExtendWith(MockitoExtension.class)
public class RoomServiceTest {

    @InjectMocks
    private RoomService service;

    @Mock
    private RoomRepository roomRepository;

    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room("Conference Room", 20);
        ReflectionTestUtils.setField(room, "id", 1L);
    }

    @Test
    void getAllRooms_ShouldReturnPageOfRooms() {
        // Given
        Page<Room> roomPage = new PageImpl<>(java.util.List.of(room));
        Pageable pageable = PageRequest.of(0, 10);

        BDDMockito.given(roomRepository.findAll(pageable))
                .willReturn(roomPage);

        // When
        Page<Room> result = service.getAllRooms(0, 10);

        // Then
        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getContent()).hasSize(1);
        Assertions.assertThat(result.getContent().get(0).getName()).isEqualTo("Conference Room");
        BDDMockito.verify(roomRepository).findAll(pageable);
    }

    @Test
    void getRoomById_ShouldReturnRoom_WhenRoomExists() {
        // Given
        BDDMockito.given(roomRepository.findById(1L))
                .willReturn(Optional.of(room));

        // When
        Room result = service.getRoomById(1L);

        // Then
        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getId()).isEqualTo(1L);
        Assertions.assertThat(result.getName()).isEqualTo("Conference Room");
        Assertions.assertThat(result.getCapacity()).isEqualTo(20);
    }

    @Test
    void getRoomById_ShouldThrowException_WhenRoomDoesNotExist() {
        // Given
        BDDMockito.given(roomRepository.findById(999L))
                .willReturn(Optional.empty());

        // When/Then
        Assertions.assertThatThrownBy(() -> service.getRoomById(999L))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void createRoom_ShouldCreateRoom_WhenDataIsValid() {
        // Given
        Room newRoom = new Room("Meeting Room", 15);

        BDDMockito.given(roomRepository.save(BDDMockito.any(Room.class)))
                .willAnswer(invocation -> {
                    Room saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 2L);
                    return saved;
                });

        // When
        Room createdRoom = service.createRoom(newRoom);

        // Then
        Assertions.assertThat(createdRoom).isNotNull();
        Assertions.assertThat(createdRoom.getId()).isEqualTo(2L);
        Assertions.assertThat(createdRoom.getName()).isEqualTo("Meeting Room");
        Assertions.assertThat(createdRoom.getCapacity()).isEqualTo(15);
        BDDMockito.verify(roomRepository).save(newRoom);
    }

    @Test
    void updateRoom_ShouldUpdateRoom_WhenDataIsValid() {
        // Given
        Room updatedData = new Room("Updated Conference Room", 25);

        BDDMockito.given(roomRepository.findById(1L))
                .willReturn(Optional.of(room));
        BDDMockito.given(roomRepository.existsByNameAndIdNot("Updated Conference Room", 1L))
                .willReturn(false);
        BDDMockito.given(roomRepository.save(BDDMockito.any(Room.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        // When
        Room updatedRoom = service.updateRoom(1L, updatedData);

        // Then
        Assertions.assertThat(updatedRoom.getName()).isEqualTo("Updated Conference Room");
        Assertions.assertThat(updatedRoom.getCapacity()).isEqualTo(25);
        BDDMockito.verify(roomRepository).save(room);
    }

    @Test
    void updateRoom_ShouldThrowException_WhenNameAlreadyInUse() {
        // Given
        Room updatedData = new Room("Existing Room Name", 30);

        BDDMockito.given(roomRepository.findById(1L))
                .willReturn(Optional.of(room));
        BDDMockito.given(roomRepository.existsByNameAndIdNot("Existing Room Name", 1L))
                .willReturn(true);

        // When/Then
        Assertions.assertThatThrownBy(() -> service.updateRoom(1L, updatedData))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Room name already in use");
    }

    @Test
    void updateRoom_ShouldThrowException_WhenRoomDoesNotExist() {
        // Given
        Room updatedData = new Room("Any Name", 10);

        BDDMockito.given(roomRepository.findById(999L))
                .willReturn(Optional.empty());

        // When/Then
        Assertions.assertThatThrownBy(() -> service.updateRoom(999L, updatedData))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void deactivateRoom_ShouldDeactivateRoom_WhenRoomExists() {
        // Given
        BDDMockito.given(roomRepository.findById(1L))
                .willReturn(Optional.of(room));
        BDDMockito.given(roomRepository.save(BDDMockito.any(Room.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        // When
        service.deactivateRoom(1L);

        // Then
        Assertions.assertThat(room.isInactive()).isTrue();
        BDDMockito.verify(roomRepository).findById(1L);
        BDDMockito.verify(roomRepository).save(room);
    }

    @Test
    void deactivateRoom_ShouldThrowException_WhenRoomDoesNotExist() {
        // Given
        BDDMockito.given(roomRepository.findById(999L))
                .willReturn(Optional.empty());

        // When/Then
        Assertions.assertThatThrownBy(() -> service.deactivateRoom(999L))
                .isInstanceOf(NoSuchElementException.class);
    }
}
