package com.example.knowledge_bank_backend.workspace.repository;

import com.example.knowledge_bank_backend.workspace.entity.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceRepository
        extends JpaRepository<Workspace, Long> {

    Optional<Workspace> findByWorkspaceUuid(String workspaceUuid);
}