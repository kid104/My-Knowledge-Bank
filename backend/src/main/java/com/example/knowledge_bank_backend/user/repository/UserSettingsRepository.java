package com.example.knowledge_bank_backend.user.repository;

import com.example.knowledge_bank_backend.user.entity.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSettingsRepository
        extends JpaRepository<UserSettings, Long> {

    Optional<UserSettings> findByUser_UserId(Long userId);
}