package com.example.knowledge_bank_backend.topic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TopicRequest(
        Long parentTopicId,
        @NotBlank @Size(max = 150) String name,
        @Size(max = 5000) String description,
        Integer displayOrder
) {}
