package com.example.knowledge_bank_backend.knowledge.dto;
import java.time.LocalDateTime;
public record KnowledgeItemResponse(Long itemId,String itemUuid,Long workspaceId,Long createdByUserId,
 String title,String summary,String itemType,String itemStatus,String sourceUrl,String coverImagePath,
 boolean favorite,String contentFormat,String contentText,String contentJson,
 LocalDateTime createdAt,LocalDateTime updatedAt) {}
