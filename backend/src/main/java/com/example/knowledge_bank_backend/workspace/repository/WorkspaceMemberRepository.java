package com.example.knowledge_bank_backend.workspace.repository;

import com.example.knowledge_bank_backend.workspace.entity.WorkspaceMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkspaceMemberRepository
        extends JpaRepository<WorkspaceMember, Long> {

    List<WorkspaceMember> findAllByUser_UserId(Long userId);

    List<WorkspaceMember> findAllByWorkspace_WorkspaceId(Long workspaceId);
}