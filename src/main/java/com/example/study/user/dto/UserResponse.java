package com.example.study.user.dto;

import java.time.Instant;
import java.util.UUID;

import com.example.study.user.User;

public record UserResponse(
        UUID uuid,
        String email,
        String name,
        Instant createdAt) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getUuid(),
                user.getEmail(),
                user.getName(),
                user.getCreatedAt());
    }
}
