package com.alura.roomBooker.controllers;

import java.time.LocalDateTime;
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
import com.alura.roomBooker.models.Reservation;
import com.alura.roomBooker.models.Room;
import com.alura.roomBooker.models.User;
import com.alura.roomBooker.services.ReservationService;
import com.alura.roomBooker.services.RoomService;
import com.alura.roomBooker.services.UserService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(ReservationController.class)
public class ReservationControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ReservationService reservationService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private RoomService roomService;

    private User user;
    private Room room;
    private Room inactiveRoom;
    
    @BeforeEach
    void setUp() {
        user = new User("John Doe", "john@example.com");
        room = new Room("Conference Room", 20);
        inactiveRoom = new Room("Inactive Room", 10);
        inactiveRoom.deactivate();
        
        ReflectionTestUtils.setField(user, "id", 1L);
        ReflectionTestUtils.setField(room, "id", 1L);
        ReflectionTestUtils.setField(inactiveRoom, "id", 2L);
        
        BDDMockito.given(userService.getUserById(1L)).willReturn(user);
        BDDMockito.given(roomService.getRoomById(1L)).willReturn(room);
        BDDMockito.given(roomService.getRoomById(2L)).willReturn(inactiveRoom);
    }

    @Test
    void listAllReservations_ShouldReturnPaginatedReservations() throws Exception {
        // Given
        String uri = "/api/v1/reservations";
        
        Reservation reservation1 = new Reservation(user, room,
            LocalDateTime.of(2025, 12, 1, 10, 0),
            LocalDateTime.of(2025, 12, 1, 12, 0));
        Reservation reservation2 = new Reservation(user, room,
            LocalDateTime.of(2025, 12, 2, 14, 0),
            LocalDateTime.of(2025, 12, 2, 16, 0));
        
        var page = new PageImpl<>(
            List.of(reservation1, reservation2),
            PageRequest.of(0, 10),
            2);
        
        BDDMockito.given(reservationService.getAllReservations(0, 10))
            .willReturn(page);

        // When & Then
        mvc.perform(
            get(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.pageable").exists())
        .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void listAllReservations_ShouldReturnEmptyPage_WhenNoReservationsExist() throws Exception {
        // Given
        String uri = "/api/v1/reservations";
        
        var emptyPage = new PageImpl<Reservation>(
            java.util.List.of(),
            PageRequest.of(0, 10),
            0);
        
        BDDMockito.given(reservationService.getAllReservations(0, 10))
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
    void findById_ShouldReturnReservation_WhenReservationExists() throws Exception {
        // Given
        Long reservationId = 1L;
        String uri = "/api/v1/reservations/" + reservationId;
        
        Reservation reservation = new Reservation(user, room,
            LocalDateTime.of(2025, 12, 1, 10, 0),
            LocalDateTime.of(2025, 12, 1, 12, 0));
        
        BDDMockito.given(reservationService.getReservationById(reservationId))
            .willReturn(reservation);

        // When & Then
        mvc.perform(
            get(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.userId").exists())
        .andExpect(jsonPath("$.roomName").value("Conference Room"))
        .andExpect(jsonPath("$.status").exists());
    }

    @Test
    void findById_ShouldReturnNotFound_WhenReservationDoesNotExist() throws Exception {
        // Given
        Long nonExistentId = 999L;
        String uri = "/api/v1/reservations/" + nonExistentId;
        
        BDDMockito.given(reservationService.getReservationById(nonExistentId))
            .willThrow(new ResourceNotFoundException("Reservation", nonExistentId));

        // When & Then
        mvc.perform(
            get(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void createReservation_ShouldCreateAndReturnReservation_WhenDataIsValid() throws Exception {
        // Given
        String uri = "/api/v1/reservations";
        String requestBody = """
            {
                "userId": 1,
                "roomId": 1,
                "reservationStart": "2025-12-01T10:00:00",
                "reservationEnd": "2025-12-01T12:00:00"
            }
            """;
        
        Reservation savedReservation = new Reservation(user, room,
            LocalDateTime.of(2025, 12, 1, 10, 0),
            LocalDateTime.of(2025, 12, 1, 12, 0));
        
        BDDMockito.given(reservationService.createReservation(BDDMockito.any(Reservation.class)))
            .willReturn(savedReservation);

        // When & Then
        mvc.perform(
            post(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.userId").value(1))
        .andExpect(jsonPath("$.roomName").value("Conference Room"))
        .andExpect(jsonPath("$.status").exists());
    }

    @Test
    void createReservation_ShouldReturnBadRequest_WhenRoomIsInactive() throws Exception {
        // Given
        String uri = "/api/v1/reservations";
        String requestBody = """
            {
                "userId": 1,
                "roomId": 2,
                "reservationStart": "2025-12-01T10:00:00",
                "reservationEnd": "2025-12-01T12:00:00"
            }
            """;
        
        BDDMockito.given(reservationService.createReservation(BDDMockito.any(Reservation.class)))
            .willThrow(new IllegalArgumentException("Room is inactive"));

        // When & Then
        mvc.perform(
            post(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void createReservation_ShouldReturnBadRequest_WhenConflictingReservationExists() throws Exception {
        // Given
        String uri = "/api/v1/reservations";
        String requestBody = """
            {
                "userId": 1,
                "roomId": 1,
                "reservationStart": "2025-12-01T10:00:00",
                "reservationEnd": "2025-12-01T12:00:00"
            }
            """;
        
        BDDMockito.given(reservationService.createReservation(BDDMockito.any(Reservation.class)))
            .willThrow(new IllegalArgumentException("Conflicting reservation exists"));

        // When & Then
        mvc.perform(
            post(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void updateReservation_ShouldUpdateAndReturnReservation_WhenDataIsValid() throws Exception {
        // Given
        Long reservationId = 1L;
        String uri = "/api/v1/reservations/" + reservationId;
        String requestBody = """
            {
                "userId": 1,
                "roomId": 1,
                "reservationStart": "2025-12-01T14:00:00",
                "reservationEnd": "2025-12-01T16:00:00"
            }
            """;
        
        Reservation updatedReservation = new Reservation(user, room,
            LocalDateTime.of(2025, 12, 1, 14, 0),
            LocalDateTime.of(2025, 12, 1, 16, 0));
        
        BDDMockito.given(reservationService.updateReservation(
                BDDMockito.eq(reservationId),
                BDDMockito.any(Reservation.class)))
            .willReturn(updatedReservation);

        // When & Then
        mvc.perform(
            put(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.reservationStart").exists())
        .andExpect(jsonPath("$.reservationEnd").exists());
    }

    @Test
    void updateReservation_ShouldReturnBadRequest_WhenRoomIsInactive() throws Exception {
        // Given
        Long reservationId = 1L;
        String uri = "/api/v1/reservations/" + reservationId;
        String requestBody = """
            {
                "userId": 1,
                "roomId": 2,
                "reservationStart": "2025-12-01T14:00:00",
                "reservationEnd": "2025-12-01T16:00:00"
            }
            """;
        
        BDDMockito.given(reservationService.updateReservation(
                BDDMockito.eq(reservationId),
                BDDMockito.any(Reservation.class)))
            .willThrow(new IllegalArgumentException("Room is inactive"));

        // When & Then
        mvc.perform(
            put(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void updateReservation_ShouldReturnBadRequest_WhenConflictingReservationExists() throws Exception {
        // Given
        Long reservationId = 1L;
        String uri = "/api/v1/reservations/" + reservationId;
        String requestBody = """
            {
                "userId": 1,
                "roomId": 1,
                "reservationStart": "2025-12-01T10:00:00",
                "reservationEnd": "2025-12-01T12:00:00"
            }
            """;
        
        BDDMockito.given(reservationService.updateReservation(
                BDDMockito.eq(reservationId),
                BDDMockito.any(Reservation.class)))
            .willThrow(new IllegalArgumentException("Conflicting reservation exists"));

        // When & Then
        mvc.perform(
            put(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void cancelReservation_ShouldCancelReservation_WhenReservationExists() throws Exception {
        // Given
        Long reservationId = 1L;
        String uri = "/api/v1/reservations/" + reservationId + "/cancel";
        
        BDDMockito.willDoNothing()
            .given(reservationService)
            .cancelReservation(reservationId);

        // When & Then
        mvc.perform(
            patch(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isNoContent());
    }

    @Test
    void cancelReservation_ShouldReturnNotFound_WhenReservationDoesNotExist() throws Exception {
        // Given
        Long nonExistentId = 999L;
        String uri = "/api/v1/reservations/" + nonExistentId + "/cancel";
        
        BDDMockito.willThrow(new ResourceNotFoundException("Reservation", nonExistentId))
            .given(reservationService)
            .cancelReservation(nonExistentId);

        // When & Then
        mvc.perform(
            patch(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isNotFound());
    }

}
