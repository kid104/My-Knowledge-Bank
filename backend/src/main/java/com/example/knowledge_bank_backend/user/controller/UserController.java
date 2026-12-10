package com.example.knowledge_bank_backend.user.controller;

import com.example.knowledge_bank_backend.user.dto.RegisterUserRequest;
import com.example.knowledge_bank_backend.user.dto.RegistrationResponse;
import com.example.knowledge_bank_backend.user.dto.UserResponse;
import com.example.knowledge_bank_backend.user.service.UserService;
import com.example.knowledge_bank_backend.user.dto.LoginRequest;
import com.example.knowledge_bank_backend.user.dto.LoginResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse register(
            @Valid @RequestBody RegisterUserRequest request) {

        return userService.register(request);
    }

    @GetMapping("/{userId}")
    public UserResponse getUser(@PathVariable Long userId) {
        return userService.getUser(userId);
    }

@PostMapping("/login")
public LoginResponse login(
        @Valid @RequestBody LoginRequest request) {

    return userService.login(request);
}

}