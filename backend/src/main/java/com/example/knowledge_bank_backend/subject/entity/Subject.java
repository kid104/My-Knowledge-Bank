package com.example.knowledge_bank_backend.subject.entity;

import com.example.knowledge_bank_backend.workspace.entity.Workspace;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subject_id")
    private Long subjectId;

    @Column(name = "subject_uuid", nullable = false, unique = true, length = 36)
    private String subjectUuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workspace_id", nullable = false)
    private Workspace workspace;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 20)
    private String color;

    @Column(length = 100)
    private String icon;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Column(name = "is_archived", nullable = false)
    private boolean archived = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Subject() {}

    public Subject(Workspace workspace, String name, String description,
                   String color, String icon, int displayOrder) {
        this.workspace = workspace;
        this.name = name;
        this.description = description;
        this.color = color;
        this.icon = icon;
        this.displayOrder = displayOrder;
    }

    @PrePersist
    void onCreate() {
        if (subjectUuid == null) subjectUuid = UUID.randomUUID().toString();
        createdAt = LocalDateTime.now(java.time.ZoneOffset.UTC);
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now(java.time.ZoneOffset.UTC);
    }

    public void update(String name, String description, String color,
                       String icon, int displayOrder) {
        this.name = name;
        this.description = description;
        this.color = color;
        this.icon = icon;
        this.displayOrder = displayOrder;
    }

    public void archive() { this.archived = true; }

    public Long getSubjectId() { return subjectId; }
    public String getSubjectUuid() { return subjectUuid; }
    public Workspace getWorkspace() { return workspace; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getColor() { return color; }
    public String getIcon() { return icon; }
    public int getDisplayOrder() { return displayOrder; }
    public boolean isArchived() { return archived; }
}
