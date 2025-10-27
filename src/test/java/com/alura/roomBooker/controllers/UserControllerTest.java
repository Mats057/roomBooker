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
import com.alura.roomBooker.models.User;
import com.alura.roomBooker.services.UserService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("John Doe", "john@example.com");
        ReflectionTestUtils.setField(user, "id", 1L);
    }

    @Test
    void listAll_ShouldReturnPaginatedUsers() throws Exception {
        // Given
        String uri = "/api/v1/users";
        
        User user2 = new User("Jane Smith", "jane@example.com");
        ReflectionTestUtils.setField(user2, "id", 2L);
        
        var page = new PageImpl<>(
            List.of(user, user2),
            PageRequest.of(0, 10),
            2);
        
        BDDMockito.given(userService.getAllUsers(0, 10))
            .willReturn(page);

        // When & Then
        mvc.perform(
            get(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.content[0].name").value("John Doe"))
        .andExpect(jsonPath("$.content[0].email").value("john@example.com"))
        .andExpect(jsonPath("$.content[1].name").value("Jane Smith"))
        .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void listAll_ShouldReturnEmptyPage_WhenNoUsersExist() throws Exception {
        // Given
        String uri = "/api/v1/users";
        
        var emptyPage = new PageImpl<User>(
            List.of(),
            PageRequest.of(0, 10),
            0);
        
        BDDMockito.given(userService.getAllUsers(0, 10))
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
    void findById_ShouldReturnUser_WhenUserExists() throws Exception {
        // Given
        Long userId = 1L;
        String uri = "/api/v1/users/" + userId;
        
        BDDMockito.given(userService.getUserById(userId))
            .willReturn(user);

        // When & Then
        mvc.perform(
            get(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.name").value("John Doe"))
        .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void findById_ShouldReturnNotFound_WhenUserDoesNotExist() throws Exception {
        // Given
        Long nonExistentId = 999L;
        String uri = "/api/v1/users/" + nonExistentId;
        
        BDDMockito.given(userService.getUserById(nonExistentId))
            .willThrow(new ResourceNotFoundException("User", nonExistentId));

        // When & Then
        mvc.perform(
            get(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void create_ShouldCreateAndReturnUser_WhenDataIsValid() throws Exception {
        // Given
        String uri = "/api/v1/users";
        String requestBody = """
            {
                "name": "New User",
                "email": "newuser@example.com"
            }
            """;
        
        User newUser = new User("New User", "newuser@example.com");
        ReflectionTestUtils.setField(newUser, "id", 3L);
        
        BDDMockito.given(userService.createUser(BDDMockito.any(User.class)))
            .willReturn(newUser);

        // When & Then
        mvc.perform(
            post(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(3))
        .andExpect(jsonPath("$.name").value("New User"))
        .andExpect(jsonPath("$.email").value("newuser@example.com"));
    }

    @Test
    void create_ShouldReturnBadRequest_WhenEmailIsInvalid() throws Exception {
        // Given
        String uri = "/api/v1/users";
        String requestBody = """
            {
                "name": "New User",
                "email": "invalid-email"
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
    void create_ShouldReturnBadRequest_WhenEmailAlreadyInUse() throws Exception {
        // Given
        String uri = "/api/v1/users";
        String requestBody = """
            {
                "name": "Another User",
                "email": "john@example.com"
            }
            """;
        
        BDDMockito.given(userService.createUser(BDDMockito.any(User.class)))
            .willThrow(new IllegalArgumentException("Email already in use"));

        // When & Then
        mvc.perform(
            post(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void update_ShouldUpdateAndReturnUser_WhenDataIsValid() throws Exception {
        // Given
        Long userId = 1L;
        String uri = "/api/v1/users/" + userId;
        String requestBody = """
            {
                "name": "John Updated",
                "email": "john.updated@example.com"
            }
            """;
        
        User updatedUser = new User("John Updated", "john.updated@example.com");
        ReflectionTestUtils.setField(updatedUser, "id", 1L);
        
        BDDMockito.given(userService.updateUser(
                BDDMockito.eq(userId),
                BDDMockito.any(User.class)))
            .willReturn(updatedUser);

        // When & Then
        mvc.perform(
            put(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.name").value("John Updated"))
        .andExpect(jsonPath("$.email").value("john.updated@example.com"));
    }

    @Test
    void update_ShouldReturnBadRequest_WhenEmailAlreadyInUse() throws Exception {
        // Given
        Long userId = 1L;
        String uri = "/api/v1/users/" + userId;
        String requestBody = """
            {
                "name": "John Doe",
                "email": "existing@example.com"
            }
            """;
        
        BDDMockito.given(userService.updateUser(
                BDDMockito.eq(userId),
                BDDMockito.any(User.class)))
            .willThrow(new IllegalArgumentException("Email already in use"));

        // When & Then
        mvc.perform(
            put(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void update_ShouldReturnNotFound_WhenUserDoesNotExist() throws Exception {
        // Given
        Long nonExistentId = 999L;
        String uri = "/api/v1/users/" + nonExistentId;
        String requestBody = """
            {
                "name": "Any User",
                "email": "any@example.com"
            }
            """;
        
        BDDMockito.given(userService.updateUser(
                BDDMockito.eq(nonExistentId),
                BDDMockito.any(User.class)))
            .willThrow(new ResourceNotFoundException("User", nonExistentId));

        // When & Then
        mvc.perform(
            put(uri)
                .header("Content-Type", "application/json")
                .content(requestBody)
        )
        .andExpect(status().isNotFound());
    }

    @Test
    void delete_ShouldDeleteUser_WhenUserExists() throws Exception {
        // Given
        Long userId = 1L;
        String uri = "/api/v1/users/" + userId;
        
        BDDMockito.willDoNothing()
            .given(userService)
            .deleteUser(userId);

        // When & Then
        mvc.perform(
            delete(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isNoContent());
    }

    @Test
    void delete_ShouldReturnNotFound_WhenUserDoesNotExist() throws Exception {
        // Given
        Long nonExistentId = 999L;
        String uri = "/api/v1/users/" + nonExistentId;
        
        BDDMockito.willThrow(new ResourceNotFoundException("User", nonExistentId))
            .given(userService)
            .deleteUser(nonExistentId);

        // When & Then
        mvc.perform(
            delete(uri).header("Content-Type", "application/json")
        )
        .andExpect(status().isNotFound());
    }
}
