package com.example.knowledge_bank_backend.user.repository;

import com.example.knowledge_bank_backend.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByUserUuid(String userUuid);
    

   

    Optional<User> findByUsernameIgnoreCase(String username);

    
}