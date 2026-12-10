package com.example.knowledge_bank_backend.knowledge.dto;
import jakarta.validation.constraints.*;
public record KnowledgeItemRequest(
 @NotNull Long workspaceId, @NotNull Long createdByUserId,
 @NotBlank @Size(max=255) String title, String summary,
 String itemType, String itemStatus, String sourceUrl, String coverImagePath,
 Boolean favorite, String contentFormat, String contentText, String contentJson
) {}
