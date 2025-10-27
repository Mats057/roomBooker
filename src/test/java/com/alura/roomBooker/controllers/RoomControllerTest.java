package com.alura.roomBooker.controllers;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import com.alura.roomBooker.exceptions.ResourceNotFoundException;
import com.alura.roomBooker.models.Room;
import com.alura.roomBooker.services.RoomService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(RoomController.class)
public class RoomControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private RoomService roomService;

    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room("Conference Room", 20);
        ReflectionTestUtils.setField(room, "id", 1L);
    }

    @Test
    void listAll_ShouldReturnPaginatedRooms() throws Exception {
        // Given
        String uri = "/api/v1/rooms";
        
        Room room2 = new Room("Meeting Room", 15);
        ReflectionTestUtils.setField(room2, "id", 2L);
        
        var page = new PageImpl<>(
            List.of(room, room2),
            PageRequest.of(0, 10),
            2);
        
        BDDMockito.given(roomService.getAllRooms(0, 10))
            .willReturn(page);

        // When & Then
        mvc.perform(
            get(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.content[0].name").value("Conference Room"))
        .andExpect(jsonPath("$.content[1].name").value("Meeting Room"))
        .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void listAll_ShouldReturnEmptyPage_WhenNoRoomsExist() throws Exception {
        // Given
        String uri = "/api/v1/rooms";
        
        var emptyPage = new PageImpl<Room>(
            List.of(),
            PageRequest.of(0, 10),
            0);
        
        BDDMockito.given(roomService.getAllRooms(0, 10))
            .willReturn(emptyPage);

        // When & Then
        mvc.perform(
            get(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isEmpty())
        .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void findById_ShouldReturnRoom_WhenRoomExists() throws Exception {
        // Given
        Long roomId = 1L;
        String uri = "/api/v1/rooms/" + roomId;
        
        BDDMockito.given(roomService.getRoomById(roomId))
            .willReturn(room);

        // When & Then
        mvc.perform(
            get(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.name").value("Conference Room"))
        .andExpect(jsonPath("$.capacity").value(20));
    }

    @Test
    void findById_ShouldReturnNotFound_WhenRoomDoesNotExist() throws Exception {
        // Given
        Long nonExistentId = 999L;
        String uri = "/api/v1/rooms/" + nonExistentId;
        
        BDDMockito.given(roomService.getRoomById(nonExistentId))
            .willThrow(new ResourceNotFoundException("Room", nonExistentId));

        // When & Then
        mvc.perform(
            get(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void create_ShouldCreateAndReturnRoom_WhenDataIsValid() throws Exception {
        // Given
        String uri = "/api/v1/rooms";
        String requestBody = """
            {
                "name": "New Room",
                "capacity": 30
            }
            """;
        
        Room newRoom = new Room("New Room", 30);
        ReflectionTestUtils.setField(newRoom, "id", 3L);
        
        BDDMockito.given(roomService.createRoom(BDDMockito.any(Room.class)))
            .willReturn(newRoom);

        // When & Then
        mvc.perform(
            post(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(3))
        .andExpect(jsonPath("$.name").value("New Room"))
        .andExpect(jsonPath("$.capacity").value(30));
    }

    @Test
    void create_ShouldReturnBadRequest_WhenNameIsBlank() throws Exception {
        // Given
        String uri = "/api/v1/rooms";
        String requestBody = """
            {
                "name": "",
                "capacity": 30
            }
            """;

        // When & Then
        mvc.perform(
            post(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void update_ShouldUpdateAndReturnRoom_WhenDataIsValid() throws Exception {
        // Given
        Long roomId = 1L;
        String uri = "/api/v1/rooms/" + roomId;
        String requestBody = """
            {
                "name": "Updated Conference Room",
                "capacity": 25
            }
            """;
        
        Room updatedRoom = new Room("Updated Conference Room", 25);
        ReflectionTestUtils.setField(updatedRoom, "id", 1L);
        
        BDDMockito.given(roomService.updateRoom(
                BDDMockito.eq(roomId),
                BDDMockito.any(Room.class)))
            .willReturn(updatedRoom);

        // When & Then
        mvc.perform(
            put(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.name").value("Updated Conference Room"))
        .andExpect(jsonPath("$.capacity").value(25));
    }

    @Test
    void update_ShouldReturnBadRequest_WhenNameAlreadyInUse() throws Exception {
        // Given
        Long roomId = 1L;
        String uri = "/api/v1/rooms/" + roomId;
        String requestBody = """
            {
                "name": "Existing Room Name",
                "capacity": 25
            }
            """;
        
        BDDMockito.given(roomService.updateRoom(
                BDDMockito.eq(roomId),
                BDDMockito.any(Room.class)))
            .willThrow(new IllegalArgumentException("Room name already in use"));

        // When & Then
        mvc.perform(
            put(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void update_ShouldReturnNotFound_WhenRoomDoesNotExist() throws Exception {
        // Given
        Long nonExistentId = 999L;
        String uri = "/api/v1/rooms/" + nonExistentId;
        String requestBody = """
            {
                "name": "Any Room",
                "capacity": 10
            }
            """;
        
        BDDMockito.given(roomService.updateRoom(
                BDDMockito.eq(nonExistentId),
                BDDMockito.any(Room.class)))
            .willThrow(new ResourceNotFoundException("Room", nonExistentId));

        // When & Then
        mvc.perform(
            put(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void deactivate_ShouldDeactivateRoom_WhenRoomExists() throws Exception {
        // Given
        Long roomId = 1L;
        String uri = "/api/v1/rooms/" + roomId;
        
        BDDMockito.willDoNothing()
            .given(roomService)
            .deactivateRoom(roomId);

        // When & Then
        mvc.perform(
            delete(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isNoContent());
    }

    @Test
    void deactivate_ShouldReturnNotFound_WhenRoomDoesNotExist() throws Exception {
        // Given
        Long nonExistentId = 999L;
        String uri = "/api/v1/rooms/" + nonExistentId;
        
        BDDMockito.willThrow(new ResourceNotFoundException("Room", nonExistentId))
            .given(roomService)
            .deactivateRoom(nonExistentId);

        // When & Then
        mvc.perform(
            delete(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isNotFound());
    }
}
