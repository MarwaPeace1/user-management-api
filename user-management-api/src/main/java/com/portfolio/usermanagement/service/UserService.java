package com.portfolio.usermanagement.service;

import com.portfolio.usermanagement.dto.UpdateUserRequest;
import com.portfolio.usermanagement.dto.UserResponse;
import com.portfolio.usermanagement.entity.User;
import com.portfolio.usermanagement.exception.ConflictException;
import com.portfolio.usermanagement.exception.ResourceNotFoundException;
import com.portfolio.usermanagement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository users;
    public UserService(UserRepository users) { this.users = users; }
    public List<UserResponse> findAll() { return users.findAll().stream().map(UserResponse::from).toList(); }
    public UserResponse findById(UUID id) { return UserResponse.from(getUser(id)); }
    @Transactional public UserResponse update(UUID id, UpdateUserRequest request) {
        User user = getUser(id);
        String email = request.email().trim().toLowerCase();
        if (!user.getEmail().equals(email) && users.existsByEmail(email)) throw new ConflictException("Email is already used by another account");
        user.setFirstName(request.firstName().trim()); user.setLastName(request.lastName().trim());
        user.setEmail(email); user.setRole(request.role()); user.setEnabled(request.enabled());
        return UserResponse.from(user);
    }
    public void delete(UUID id) { users.delete(getUser(id)); }
    private User getUser(UUID id) { return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found: " + id)); }
}
