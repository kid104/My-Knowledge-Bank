package com.example.knowledge_bank_backend.knowledge.enrichment.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public record ConceptRequest(@NotBlank @Size(max=255) String name, String definition, String description) {}
