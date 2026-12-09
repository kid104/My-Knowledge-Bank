package com.example.knowledge_bank_backend.workspace.dto;

public record WorkspaceResponse(
        Long workspaceId,
        String workspaceUuid,
        String name,
        String description,
        String workspaceType,
        String memberRole) {
}