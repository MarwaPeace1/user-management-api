package com.portfolio.usermanagement.controller;

import com.portfolio.usermanagement.dto.UpdateUserRequest;
import com.portfolio.usermanagement.dto.UserResponse;
import com.portfolio.usermanagement.repository.UserRepository;
import com.portfolio.usermanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController @RequestMapping("/api/users")
public class UserController {
    private final UserService userService; private final UserRepository users;
    public UserController(UserService userService, UserRepository users) { this.userService = userService; this.users = users; }
    @GetMapping("/me") public UserResponse me(Authentication authentication) {
        return UserResponse.from(users.findByEmail(authentication.getName()).orElseThrow());
    }
    @GetMapping @PreAuthorize("hasRole('ADMIN')") public List<UserResponse> findAll() { return userService.findAll(); }
    @GetMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public UserResponse findById(@PathVariable UUID id) { return userService.findById(id); }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public UserResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request) { return userService.update(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')") public void delete(@PathVariable UUID id) { userService.delete(id); }
}
