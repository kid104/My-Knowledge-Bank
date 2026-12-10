package com.example.knowledge_bank_backend.organization.controller;

import com.example.knowledge_bank_backend.organization.dto.*;
import com.example.knowledge_bank_backend.organization.service.KnowledgeItemOrganizationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/knowledge-items/{itemId}")
public class KnowledgeItemOrganizationController {
    private final KnowledgeItemOrganizationService service;

    public KnowledgeItemOrganizationController(KnowledgeItemOrganizationService service) {
        this.service = service;
    }

    @GetMapping("/topics")
    public List<AssignedTopicResponse> getTopics(@PathVariable Long workspaceId, @PathVariable Long itemId) {
        return service.getTopics(workspaceId, itemId);
    }

    @PutMapping("/topics")
    public List<AssignedTopicResponse> replaceTopics(@PathVariable Long workspaceId,
            @PathVariable Long itemId, @Valid @RequestBody IdListRequest request) {
        return service.replaceTopics(workspaceId, itemId, request);
    }

    @GetMapping("/tags")
    public List<AssignedTagResponse> getTags(@PathVariable Long workspaceId, @PathVariable Long itemId) {
        return service.getTags(workspaceId, itemId);
    }

    @PutMapping("/tags")
    public List<AssignedTagResponse> replaceTags(@PathVariable Long workspaceId,
            @PathVariable Long itemId, @Valid @RequestBody IdListRequest request) {
        return service.replaceTags(workspaceId, itemId, request);
    }
}
