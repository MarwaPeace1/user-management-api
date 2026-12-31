package com.portfolio.usermanagement.dto;

import com.portfolio.usermanagement.entity.Role;
import com.portfolio.usermanagement.entity.User;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(UUID id, String firstName, String lastName, String email, Role role,
                           boolean enabled, Instant createdAt, Instant updatedAt) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                user.getRole(), user.isEnabled(), user.getCreatedAt(), user.getUpdatedAt());
    }
}
