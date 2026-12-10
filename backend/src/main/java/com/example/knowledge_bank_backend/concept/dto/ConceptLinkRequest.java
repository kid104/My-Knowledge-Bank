package com.example.knowledge_bank_backend.concept.dto;
import jakarta.validation.constraints.NotNull;
import java.util.List;
public record ConceptLinkRequest(@NotNull List<Long> conceptIds) {}
