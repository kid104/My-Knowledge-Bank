package com.example.knowledge_bank_backend.subject.dto;

public record SubjectResponse(
        Long subjectId,
        String subjectUuid,
        Long workspaceId,
        String name,
        String description,
        String color,
        String icon,
        int displayOrder,
        boolean archived
) {}
