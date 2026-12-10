package com.example.knowledge_bank_backend.tag.entity;

import com.example.knowledge_bank_backend.workspace.entity.Workspace;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tags")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id")
    private Long tagId;

    @Column(name = "tag_uuid", nullable = false, unique = true, length = 36)
    private String tagUuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workspace_id", nullable = false)
    private Workspace workspace;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 20)
    private String color;

    @Column(name = "is_archived", nullable = false)
    private boolean archived = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Tag() {}

    public Tag(Workspace workspace, String name, String color) {
        this.workspace = workspace;
        this.name = name;
        this.color = color;
    }

    @PrePersist
    void onCreate() {
        if (tagUuid == null) tagUuid = UUID.randomUUID().toString();
        createdAt = LocalDateTime.now(java.time.ZoneOffset.UTC);
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() { updatedAt = LocalDateTime.now(java.time.ZoneOffset.UTC); }

    public void update(String name, String color) {
        this.name = name;
        this.color = color;
    }

    public void archive() { this.archived = true; }

    public Long getTagId() { return tagId; }
    public String getTagUuid() { return tagUuid; }
    public Workspace getWorkspace() { return workspace; }
    public String getName() { return name; }
    public String getColor() { return color; }
    public boolean isArchived() { return archived; }
}
