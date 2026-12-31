package com.portfolio.usermanagement.service;

import com.portfolio.usermanagement.dto.*;
import com.portfolio.usermanagement.entity.Role;
import com.portfolio.usermanagement.entity.User;
import com.portfolio.usermanagement.exception.ConflictException;
import com.portfolio.usermanagement.repository.UserRepository;
import com.portfolio.usermanagement.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager; private final JwtService jwtService;
    public AuthService(UserRepository users, PasswordEncoder encoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.users = users; this.encoder = encoder; this.authenticationManager = authenticationManager; this.jwtService = jwtService;
    }
    @Transactional public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmail(request.email().trim().toLowerCase())) throw new ConflictException("An account with this email already exists");
        User user = new User(); user.setFirstName(request.firstName().trim()); user.setLastName(request.lastName().trim());
        user.setEmail(request.email()); user.setPassword(encoder.encode(request.password())); user.setRole(Role.ROLE_USER);
        users.save(user);
        return response(user);
    }
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password()));
        User user = users.findByEmail(request.email()).orElseThrow();
        return response(user);
    }
    private AuthResponse response(User user) { return new AuthResponse(jwtService.generateToken(user), "Bearer", jwtService.getExpirationMs() / 1000, UserResponse.from(user)); }
}
