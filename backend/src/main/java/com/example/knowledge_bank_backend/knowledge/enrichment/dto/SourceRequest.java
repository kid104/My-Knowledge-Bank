package com.example.knowledge_bank_backend.knowledge.enrichment.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
public record SourceRequest(@NotBlank String sourceType, @NotBlank @Size(max=255) String title,
 @Size(max=2048) String url, String author, String publisher, LocalDate publishedAt,
 String citationText, String notes) {}
