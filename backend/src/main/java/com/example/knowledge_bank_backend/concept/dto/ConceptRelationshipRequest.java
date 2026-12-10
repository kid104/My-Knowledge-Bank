package com.example.knowledge_bank_backend.concept.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public record ConceptRelationshipRequest(@NotNull Long fromConceptId,@NotNull Long toConceptId,@NotBlank String relationshipType,String description) {}
