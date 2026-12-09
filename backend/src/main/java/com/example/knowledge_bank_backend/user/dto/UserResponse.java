package com.example.knowledge_bank_backend.user.dto;

public record UserResponse(
        Long userId,
        String userUuid,
        String email,
        String username,
        String fullName,
        String accountStatus,
        boolean emailVerified) {
}