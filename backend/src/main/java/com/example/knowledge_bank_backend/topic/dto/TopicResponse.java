package com.example.knowledge_bank_backend.topic.dto;

public record TopicResponse(
        Long topicId,
        String topicUuid,
        Long subjectId,
        Long parentTopicId,
        String name,
        String description,
        int displayOrder,
        boolean archived
) {}
