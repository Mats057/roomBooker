package com.alura.roomBooker.services;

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

import com.alura.roomBooker.exceptions.ResourceNotFoundException;
import com.alura.roomBooker.models.User;
import com.alura.roomBooker.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @InjectMocks
    private UserService service;

    @Mock
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("John Doe", "john.doe@example.com");
        ReflectionTestUtils.setField(user, "id", 1L);
    }

    @Test
    void getAllUsers_ShouldReturnPageOfUsers() {
        // Given
        Page<User> userPage = new PageImpl<>(java.util.List.of(user));
        Pageable pageable = PageRequest.of(0, 10);

        BDDMockito.given(userRepository.findAll(pageable))
                .willReturn(userPage);

        // When
        Page<User> result = service.getAllUsers(0, 10);

        // Then
        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getContent()).hasSize(1);
        Assertions.assertThat(result.getContent().get(0).getName()).isEqualTo("John Doe");
        Assertions.assertThat(result.getContent().get(0).getEmail()).isEqualTo("john.doe@example.com");
        BDDMockito.verify(userRepository).findAll(pageable);
    }

    @Test
    void getUserById_ShouldReturnUser_WhenUserExists() {
        // Given
        BDDMockito.given(userRepository.findById(1L))
                .willReturn(Optional.of(user));

        // When
        User result = service.getUserById(1L);

        // Then
        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getId()).isEqualTo(1L);
        Assertions.assertThat(result.getName()).isEqualTo("John Doe");
        Assertions.assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void getUserById_ShouldThrowException_WhenUserDoesNotExist() {
        // Given
        BDDMockito.given(userRepository.findById(999L))
                .willReturn(Optional.empty());

        // When/Then
        Assertions.assertThatThrownBy(() -> service.getUserById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User")
                .hasMessageContaining("999");
    }

    @Test
    void createUser_ShouldCreateUser_WhenDataIsValid() {
        // Given
        User newUser = new User("Jane Smith", "jane.smith@example.com");

        BDDMockito.given(userRepository.existsByEmail("jane.smith@example.com"))
                .willReturn(false);
        BDDMockito.given(userRepository.save(BDDMockito.any(User.class)))
                .willAnswer(invocation -> {
                    User saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 2L);
                    return saved;
                });

        // When
        User createdUser = service.createUser(newUser);

        // Then
        Assertions.assertThat(createdUser).isNotNull();
        Assertions.assertThat(createdUser.getId()).isEqualTo(2L);
        Assertions.assertThat(createdUser.getName()).isEqualTo("Jane Smith");
        Assertions.assertThat(createdUser.getEmail()).isEqualTo("jane.smith@example.com");
        BDDMockito.verify(userRepository).existsByEmail("jane.smith@example.com");
        BDDMockito.verify(userRepository).save(newUser);
    }

    @Test
    void createUser_ShouldThrowException_WhenEmailAlreadyInUse() {
        // Given
        User newUser = new User("Another User", "john.doe@example.com");

        BDDMockito.given(userRepository.existsByEmail("john.doe@example.com"))
                .willReturn(true);

        // When/Then
        Assertions.assertThatThrownBy(() -> service.createUser(newUser))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email already in use");
    }

    @Test
    void updateUser_ShouldUpdateUser_WhenDataIsValid() {
        // Given
        User updatedData = new User("John Updated", "john.updated@example.com");

        BDDMockito.given(userRepository.findById(1L))
                .willReturn(Optional.of(user));
        BDDMockito.given(userRepository.existsByEmailAndIdNot("john.updated@example.com", 1L))
                .willReturn(false);
        BDDMockito.given(userRepository.save(BDDMockito.any(User.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        // When
        User updatedUser = service.updateUser(1L, updatedData);

        // Then
        Assertions.assertThat(updatedUser.getName()).isEqualTo("John Updated");
        Assertions.assertThat(updatedUser.getEmail()).isEqualTo("john.updated@example.com");
        BDDMockito.verify(userRepository).save(user);
    }

    @Test
    void updateUser_ShouldThrowException_WhenEmailAlreadyInUse() {
        // Given
        User updatedData = new User("John Doe", "existing@example.com");

        BDDMockito.given(userRepository.findById(1L))
                .willReturn(Optional.of(user));
        BDDMockito.given(userRepository.existsByEmailAndIdNot("existing@example.com", 1L))
                .willReturn(true);

        // When/Then
        Assertions.assertThatThrownBy(() -> service.updateUser(1L, updatedData))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email already in use");
    }

    @Test
    void updateUser_ShouldThrowException_WhenUserDoesNotExist() {
        // Given
        User updatedData = new User("Any Name", "any@example.com");

        BDDMockito.given(userRepository.findById(999L))
                .willReturn(Optional.empty());

        // When/Then
        Assertions.assertThatThrownBy(() -> service.updateUser(999L, updatedData))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User")
                .hasMessageContaining("999");
    }

    @Test
    void deleteUser_ShouldDeleteUser_WhenUserExists() {
        // Given
        BDDMockito.given(userRepository.findById(1L))
                .willReturn(Optional.of(user));
        BDDMockito.willDoNothing()
                .given(userRepository)
                .delete(user);

        // When
        service.deleteUser(1L);

        // Then
        BDDMockito.verify(userRepository).findById(1L);
        BDDMockito.verify(userRepository).delete(user);
    }

    @Test
    void deleteUser_ShouldThrowException_WhenUserDoesNotExist() {
        // Given
        BDDMockito.given(userRepository.findById(999L))
                .willReturn(Optional.empty());

        // When/Then
        Assertions.assertThatThrownBy(() -> service.deleteUser(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User")
                .hasMessageContaining("999");
    }
}
