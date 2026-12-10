package com.example.knowledge_bank_backend.knowledge.enrichment.dto;
import jakarta.validation.constraints.NotBlank;
public record ConceptRelationshipRequest(Long fromConceptId, Long toConceptId,
 @NotBlank String relationshipType, String description) {}
