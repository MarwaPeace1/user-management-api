package com.portfolio.usermanagement.service;

import com.portfolio.usermanagement.dto.UpdateUserRequest;
import com.portfolio.usermanagement.entity.Role;
import com.portfolio.usermanagement.entity.User;
import com.portfolio.usermanagement.exception.ResourceNotFoundException;
import com.portfolio.usermanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository users;
    @InjectMocks UserService service;
    private UUID id;
    private User user;
    @BeforeEach void setUp() {
        id = UUID.randomUUID(); user = new User(); user.setFirstName("Marwa"); user.setLastName("Developer");
        user.setEmail("marwa@example.com"); user.setPassword("hashed"); user.setRole(Role.ROLE_USER);
    }
    @Test void findByIdReturnsUserWhenItExists() {
        when(users.findById(id)).thenReturn(Optional.of(user));
        assertEquals("marwa@example.com", service.findById(id).email());
    }
    @Test void findByIdThrowsWhenUserDoesNotExist() {
        when(users.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(id));
    }
    @Test void updateChangesUserFields() {
        when(users.findById(id)).thenReturn(Optional.of(user));
        when(users.existsByEmail("new@example.com")).thenReturn(false);
        var request = new UpdateUserRequest("New", "Name", "new@example.com", Role.ROLE_ADMIN, true);
        var result = service.update(id, request);
        assertEquals("new@example.com", result.email());
        assertEquals(Role.ROLE_ADMIN, result.role());
    }
    @Test void deleteRemovesExistingUser() {
        when(users.findById(id)).thenReturn(Optional.of(user));
        service.delete(id);
        verify(users).delete(user);
    }
}
