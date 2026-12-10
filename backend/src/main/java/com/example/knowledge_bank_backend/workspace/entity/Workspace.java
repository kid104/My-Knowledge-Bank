package com.example.knowledge_bank_backend.workspace.entity;

import com.example.knowledge_bank_backend.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "workspaces")
public class Workspace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "workspace_id")
    private Long workspaceId;

    @Column(name = "workspace_uuid", nullable = false, unique = true, length = 36)
    private String workspaceUuid;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "workspace_type", nullable = false, length = 30)
    private String workspaceType = "PERSONAL";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Workspace() {
    }

    public Workspace(String name, String description, User createdBy) {
        this.name = name;
        this.description = description;
        this.createdBy = createdBy;
    }

    @PrePersist
    protected void onCreate() {
        if (workspaceUuid == null) {
            workspaceUuid = UUID.randomUUID().toString();
        }

        createdAt = LocalDateTime.now(java.time.ZoneOffset.UTC);
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now(java.time.ZoneOffset.UTC);
    }

    public Long getWorkspaceId() {
        return workspaceId;
    }

    public String getWorkspaceUuid() {
        return workspaceUuid;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getWorkspaceType() {
        return workspaceType;
    }

    public User getCreatedBy() {
        return createdBy;
    }
}