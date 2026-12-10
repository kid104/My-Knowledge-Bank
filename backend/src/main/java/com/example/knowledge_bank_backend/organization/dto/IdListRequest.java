package com.example.knowledge_bank_backend.organization.dto;
import jakarta.validation.constraints.NotNull;
import java.util.List;
public record IdListRequest(@NotNull List<Long> ids) {}
