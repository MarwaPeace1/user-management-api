package com.portfolio.usermanagement.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresIn, UserResponse user) {}
