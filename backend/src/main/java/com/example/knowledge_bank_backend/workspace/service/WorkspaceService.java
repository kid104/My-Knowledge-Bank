package com.example.knowledge_bank_backend.workspace.service;

import com.example.knowledge_bank_backend.user.entity.User;
import com.example.knowledge_bank_backend.workspace.dto.WorkspaceResponse;
import com.example.knowledge_bank_backend.workspace.entity.Workspace;
import com.example.knowledge_bank_backend.workspace.entity.WorkspaceMember;
import com.example.knowledge_bank_backend.workspace.repository.WorkspaceMemberRepository;
import com.example.knowledge_bank_backend.workspace.repository.WorkspaceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository memberRepository;

    public WorkspaceService(
            WorkspaceRepository workspaceRepository,
            WorkspaceMemberRepository memberRepository) {
        this.workspaceRepository = workspaceRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public WorkspaceResponse createPersonalWorkspace(
            User user,
            String workspaceName) {

        String name = (workspaceName == null ||
                workspaceName.isBlank())
                        ? user.getFullName() + "'s Personal Workspace"
                        : workspaceName.trim();

        Workspace workspace = new Workspace(
                name,
                "Personal knowledge workspace",
                user);

        Workspace savedWorkspace = workspaceRepository.save(workspace);

        WorkspaceMember owner = new WorkspaceMember(
                savedWorkspace,
                user,
                "OWNER");

        memberRepository.save(owner);

        return toResponse(savedWorkspace, "OWNER");
    }

    @Transactional(readOnly = true)
    public WorkspaceResponse getWorkspace(Long workspaceId) {

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new NoSuchElementException("Workspace not found"));

        return toResponse(workspace, null);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceResponse> getUserWorkspaces(Long userId) {

        return memberRepository.findAllByUser_UserId(userId)
                .stream()
                .map(member -> toResponse(
                        member.getWorkspace(),
                        member.getMemberRole()))
                .toList();
    }

    private WorkspaceResponse toResponse(
            Workspace workspace,
            String memberRole) {

        return new WorkspaceResponse(
                workspace.getWorkspaceId(),
                workspace.getWorkspaceUuid(),
                workspace.getName(),
                workspace.getDescription(),
                workspace.getWorkspaceType(),
                memberRole);
    }
}