package com.example.knowledge_bank_backend.subject.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubjectRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 5000) String description,
        @Size(max = 20) String color,
        @Size(max = 100) String icon,
        Integer displayOrder
) {}
