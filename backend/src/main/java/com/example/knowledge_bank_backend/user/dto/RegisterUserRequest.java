package com.example.knowledge_bank_backend.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(

        @NotBlank(message = "Email is required") @Email(message = "Enter a valid email address") @Size(max = 255) String email,

        @NotBlank(message = "Username is required") @Size(min = 3, max = 100, message = "Username must contain 3 to 100 characters") String username,

        @NotBlank(message = "Password is required") @Size(min = 8, max = 100, message = "Password must contain at least 8 characters") String password,

        @NotBlank(message = "Full name is required") @Size(max = 200) String fullName,

        @Size(max = 200) String workspaceName) {
}