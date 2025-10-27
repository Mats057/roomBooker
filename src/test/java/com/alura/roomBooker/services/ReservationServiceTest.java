package com.alura.roomBooker.services;

import java.time.LocalDateTime;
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

import com.alura.roomBooker.models.Reservation;
import com.alura.roomBooker.models.Room;
import com.alura.roomBooker.models.User;
import com.alura.roomBooker.repositories.ReservationRepository;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {

    private static final LocalDateTime BASE_START = LocalDateTime.of(2025, 7, 1, 14, 0);
    private static final LocalDateTime BASE_END = LocalDateTime.of(2025, 7, 1, 16, 0);

    private Room room;
    private User user;

    @InjectMocks
    private ReservationService service;

    @Mock
    private ReservationRepository reservationRepository;

    @BeforeEach
    void setUp() {
        room = new Room("Room", 10);
        user = new User("John Doe", "john.doe@example.com");

        ReflectionTestUtils.setField(room, "id", 1L);
        ReflectionTestUtils.setField(user, "id", 1L);
    }

    @Test
    void getAllReservations_ShouldReturnPageOfReservations() {
        // Given
        Reservation reservation1 = new Reservation(user, room, BASE_START, BASE_END);
        Reservation reservation2 = new Reservation(user, room,
                BASE_START.plusDays(1), BASE_END.plusDays(1));

        ReflectionTestUtils.setField(reservation1, "id", 1L);
        ReflectionTestUtils.setField(reservation2, "id", 2L);

        Page<Reservation> reservationPage = new PageImpl<>(
                java.util.List.of(reservation1, reservation2));
        Pageable pageable = PageRequest.of(0, 10);

        BDDMockito.given(reservationRepository.findAll(pageable))
                .willReturn(reservationPage);

        // When
        Page<Reservation> result = service.getAllReservations(0, 10);

        // Then
        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getContent()).hasSize(2);
        Assertions.assertThat(result.getContent().get(0).getId()).isEqualTo(1L);
        Assertions.assertThat(result.getContent().get(1).getId()).isEqualTo(2L);
        BDDMockito.verify(reservationRepository).findAll(pageable);
    }

    @Test
    void getReservationById_ShouldReturnReservation_WhenReservationExists() {
        // Given
        Reservation reservation = new Reservation(user, room, BASE_START, BASE_END);
        ReflectionTestUtils.setField(reservation, "id", 1L);

        BDDMockito.given(reservationRepository.findById(1L))
                .willReturn(Optional.of(reservation));

        // When
        Reservation result = service.getReservationById(1L);

        // Then
        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getId()).isEqualTo(1L);
        Assertions.assertThat(result.getUser()).isEqualTo(user);
        Assertions.assertThat(result.getRoom()).isEqualTo(room);
        Assertions.assertThat(result.getReservationStart()).isEqualTo(BASE_START);
        Assertions.assertThat(result.getReservationEnd()).isEqualTo(BASE_END);
        BDDMockito.verify(reservationRepository).findById(1L);
    }

    @Test
    void getReservationById_ShouldThrowException_WhenReservationDoesNotExist() {
        // Given
        BDDMockito.given(reservationRepository.findById(999L))
                .willReturn(Optional.empty());

        // When/Then
        Assertions.assertThatThrownBy(() -> service.getReservationById(999L))
                .isInstanceOf(NoSuchElementException.class);
        BDDMockito.verify(reservationRepository).findById(999L);
    }

    @Test
    void createReservation_ShouldCreateReservation_WhenDataIsValid() {
        // Given
        Reservation reservation = new Reservation(user, room, BASE_START, BASE_END);

        BDDMockito.given(reservationRepository.existsByRoomAndTimeOverlap(
                BDDMockito.anyLong(),
                BDDMockito.any(LocalDateTime.class),
                BDDMockito.any(LocalDateTime.class)))
                .willReturn(false);

        BDDMockito.given(reservationRepository.save(BDDMockito.any(Reservation.class)))
                .willAnswer(invocation -> {
                    Reservation saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 1L);
                    return saved;
                });

        // When
        Reservation createdReservation = service.createReservation(reservation);

        // Then
        Assertions.assertThat(createdReservation).isNotNull();
        Assertions.assertThat(createdReservation.getId()).isEqualTo(1L);
        Assertions.assertThat(createdReservation.getRoom()).isEqualTo(room);
        Assertions.assertThat(createdReservation.getReservationStart()).isEqualTo(BASE_START);
        Assertions.assertThat(createdReservation.getReservationEnd()).isEqualTo(BASE_END);
    }

    @Test
    void createReservation_ShouldThrowException_WhenRoomIsInactive() {
        // Given
        room.deactivate();
        Reservation reservation = new Reservation(user, room, BASE_START, BASE_END);

        // When/Then
        Assertions.assertThatThrownBy(() -> service.createReservation(reservation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Room is inactive");
    }

    @Test
    void createReservation_ShouldThrowException_WhenConflictingReservationExists() {
        // Given
        Reservation conflictingReservation = new Reservation(user, room,
                BASE_START, BASE_END);

        BDDMockito.given(reservationRepository.existsByRoomAndTimeOverlap(
                BDDMockito.anyLong(),
                BDDMockito.any(LocalDateTime.class),
                BDDMockito.any(LocalDateTime.class)))
                .willReturn(true);

        // When/Then
        Assertions.assertThatThrownBy(() -> service.createReservation(conflictingReservation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Conflicting reservation exists");
    }

    @Test
    void cancelReservation_ShouldCancelReservation_WhenReservationExists() {
        // Given
        Reservation reservation = new Reservation(user, room, BASE_START, BASE_END);
        ReflectionTestUtils.setField(reservation, "id", 1L);

        BDDMockito.given(reservationRepository.findById(1L))
                .willReturn(Optional.of(reservation));
        BDDMockito.given(reservationRepository.save(BDDMockito.any(Reservation.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        // When
        service.cancelReservation(1L);

        // Then
        Assertions.assertThat(reservation.isActive()).isFalse();
        BDDMockito.verify(reservationRepository).findById(1L);
        BDDMockito.verify(reservationRepository).save(reservation);
    }

    @Test
    void cancelReservation_ShouldThrowException_WhenReservationDoesNotExist() {
        // Given
        Long nonExistentId = 999L;
        BDDMockito.given(reservationRepository.findById(nonExistentId))
                .willReturn(java.util.Optional.empty());

        // When/Then
        Assertions.assertThatThrownBy(() -> service.cancelReservation(nonExistentId))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void updateReservation_ShouldUpdateReservation_WhenDataIsValid() {
        // Given
        Reservation existingReservation = new Reservation(user, room, BASE_START, BASE_END);
        ReflectionTestUtils.setField(existingReservation, "id", 1L);

        Reservation updatedData = new Reservation(user, room,
                BASE_START.plusDays(1), BASE_END.plusDays(1));

        BDDMockito.given(reservationRepository.findById(1L))
                .willReturn(java.util.Optional.of(existingReservation));
        BDDMockito.given(reservationRepository.existsByRoomAndTimeOverlap(
                BDDMockito.anyLong(),
                BDDMockito.any(LocalDateTime.class),
                BDDMockito.any(LocalDateTime.class)))
                .willReturn(false);
        BDDMockito.given(reservationRepository.save(BDDMockito.any(Reservation.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        // When
        Reservation updatedReservation = service.updateReservation(1L, updatedData);

        // Then
        Assertions.assertThat(updatedReservation.getReservationStart()).isEqualTo(BASE_START.plusDays(1));
        Assertions.assertThat(updatedReservation.getReservationEnd()).isEqualTo(BASE_END.plusDays(1));
    }

    @Test
    void updateReservation_ShouldThrowException_WhenConflictingReservationExists() {
        // Given
        Reservation existingReservation = new Reservation(user, room,
                BASE_START.plusDays(2), BASE_END.plusDays(2));
        ReflectionTestUtils.setField(existingReservation, "id", 2L);

        Reservation conflictingUpdate = new Reservation(user, room,
                BASE_START.plusMinutes(30), BASE_END.plusMinutes(30));

        BDDMockito.given(reservationRepository.findById(2L))
                .willReturn(java.util.Optional.of(existingReservation));
        BDDMockito.given(reservationRepository.existsByRoomAndTimeOverlap(
                BDDMockito.anyLong(),
                BDDMockito.any(LocalDateTime.class),
                BDDMockito.any(LocalDateTime.class)))
                .willReturn(true);

        // When/Then
        Assertions.assertThatThrownBy(() -> service.updateReservation(2L, conflictingUpdate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Conflicting reservation exists");
    }

    @Test
    void updateReservation_ShouldThrowException_WhenRoomIsInactive() {
        // Given
        room.deactivate();

        Reservation existingReservation = new Reservation(user, room, BASE_START, BASE_END);
        ReflectionTestUtils.setField(existingReservation, "id", 1L);

        Reservation updatedData = new Reservation(user, room,
                BASE_START.plusDays(1), BASE_END.plusDays(1));

        BDDMockito.given(reservationRepository.findById(1L))
                .willReturn(Optional.of(existingReservation));

        // When/Then
        Assertions.assertThatThrownBy(() -> service.updateReservation(1L, updatedData))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Room is inactive");
    }
}
