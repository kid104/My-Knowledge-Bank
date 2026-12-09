package com.example.knowledge_bank_backend.workspace.controller;

import com.example.knowledge_bank_backend.workspace.dto.WorkspaceResponse;
import com.example.knowledge_bank_backend.workspace.service.WorkspaceService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces")
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public WorkspaceController(WorkspaceService workspaceService) {
        this.workspaceService = workspaceService;
    }

    @GetMapping("/{workspaceId}")
    public WorkspaceResponse getWorkspace(
            @PathVariable Long workspaceId) {

        return workspaceService.getWorkspace(workspaceId);
    }

    @GetMapping("/user/{userId}")
    public List<WorkspaceResponse> getUserWorkspaces(
            @PathVariable Long userId) {

        return workspaceService.getUserWorkspaces(userId);
    }
}