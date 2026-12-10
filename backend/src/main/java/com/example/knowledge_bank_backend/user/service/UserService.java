package com.example.knowledge_bank_backend.user.service;

import com.example.knowledge_bank_backend.user.dto.RegisterUserRequest;
import com.example.knowledge_bank_backend.user.dto.RegistrationResponse;
import com.example.knowledge_bank_backend.user.dto.UserResponse;
import com.example.knowledge_bank_backend.user.entity.User;
import com.example.knowledge_bank_backend.user.entity.UserSettings;
import com.example.knowledge_bank_backend.user.repository.UserRepository;
import com.example.knowledge_bank_backend.workspace.dto.WorkspaceResponse;
import com.example.knowledge_bank_backend.workspace.service.WorkspaceService;
import com.example.knowledge_bank_backend.user.repository.UserSettingsRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.knowledge_bank_backend.user.dto.LoginRequest;
import com.example.knowledge_bank_backend.user.dto.LoginResponse;
import java.util.List;

import java.util.NoSuchElementException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserSettingsRepository userSettingsRepository;
    private final PasswordEncoder passwordEncoder;
    private final WorkspaceService workspaceService;

    public UserService(
            UserRepository userRepository,
            UserSettingsRepository userSettingsRepository,
            PasswordEncoder passwordEncoder,
            WorkspaceService workspaceService) {
        this.userRepository = userRepository;
        this.userSettingsRepository = userSettingsRepository;
        this.passwordEncoder = passwordEncoder;
        this.workspaceService = workspaceService;
    }

    @Transactional
    public RegistrationResponse register(RegisterUserRequest request) {

        String email = request.email().trim();
        String username = request.username().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists");
        }

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException(
                    "This username is already taken");
        }

        String hashedPassword = passwordEncoder.encode(request.password());

        User user = new User(
                email,
                username,
                hashedPassword,
                request.fullName().trim());

        User savedUser = userRepository.save(user);

        userSettingsRepository.save(new UserSettings(savedUser));

        WorkspaceResponse workspace = workspaceService.createPersonalWorkspace(
                savedUser,
                request.workspaceName());

        return new RegistrationResponse(
                "Account registered successfully",
                toResponse(savedUser),
                workspace);
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        return toResponse(user);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getUserUuid(),
                user.getEmail(),
                user.getUsername(),
                user.getFullName(),
                user.getAccountStatus(),
                user.isEmailVerified());
    }


@Transactional(readOnly = true)
public LoginResponse login(LoginRequest request) {

    String identifier = request.identifier().trim();

    User user = userRepository.findByEmailIgnoreCase(identifier)
            .or(() -> userRepository.findByUsernameIgnoreCase(identifier))
            .orElseThrow(() -> new IllegalArgumentException("Invalid email/username or password"));

    if (!passwordEncoder.matches(
            request.password(),
            user.getPasswordHash())) {

        throw new IllegalArgumentException(
                "Invalid email/username or password");
    }

    if (!"ACTIVE".equalsIgnoreCase(user.getAccountStatus())) {
        throw new IllegalArgumentException(
                "This account is not active");
    }

    List<WorkspaceResponse> workspaces = workspaceService.getUserWorkspaces(user.getUserId());

    WorkspaceResponse personalWorkspace = workspaces.stream()
            .filter(w -> "PERSONAL".equalsIgnoreCase(w.workspaceType()))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException(
                    "Personal workspace not found"));

    return new LoginResponse(
            "Login successful",
            toResponse(user),
            personalWorkspace);
}

}