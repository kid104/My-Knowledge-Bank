package com.example.knowledge_bank_backend.tag.dto;

public record TagResponse(
        Long tagId,
        String tagUuid,
        Long workspaceId,
        String name,
        String color,
        boolean archived
) {}
