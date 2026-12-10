package com.example.knowledge_bank_backend.knowledge.enrichment.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
public record AttachmentRequest(@NotBlank String originalFileName, @NotBlank String storedFileName,
 String mimeType, @NotNull @PositiveOrZero Long fileSizeBytes, @NotBlank String storagePath,
 String checksumSha256) {}
