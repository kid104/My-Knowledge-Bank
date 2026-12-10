
package com.example.knowledge_bank_backend.user.dto;

import com.example.knowledge_bank_backend.workspace.dto.WorkspaceResponse;

public record LoginResponse(
        String message,
        UserResponse user,
        WorkspaceResponse personalWorkspace) {
}
