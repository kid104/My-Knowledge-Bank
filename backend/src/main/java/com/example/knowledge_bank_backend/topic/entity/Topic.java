package com.example.knowledge_bank_backend.topic.entity;

import com.example.knowledge_bank_backend.subject.entity.Subject;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "topics")
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "topic_id")
    private Long topicId;

    @Column(name = "topic_uuid", nullable = false, unique = true, length = 36)
    private String topicUuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_topic_id")
    private Topic parentTopic;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "display_order", nullable = false)
    private int displayOrder = 0;

    @Column(name = "is_archived", nullable = false)
    private boolean archived = false;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Topic() {}

    public Topic(Subject subject, Topic parentTopic, String name,
                 String description, int displayOrder) {
        this.subject = subject;
        this.parentTopic = parentTopic;
        this.name = name;
        this.description = description;
        this.displayOrder = displayOrder;
    }

    @PrePersist
    void onCreate() {
        if (topicUuid == null) topicUuid = UUID.randomUUID().toString();
        createdAt = LocalDateTime.now(java.time.ZoneOffset.UTC);
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now(java.time.ZoneOffset.UTC);
    }

    public void update(Topic parentTopic, String name,
                       String description, int displayOrder) {
        this.parentTopic = parentTopic;
        this.name = name;
        this.description = description;
        this.displayOrder = displayOrder;
    }

    public void archive() { this.archived = true; }

    public Long getTopicId() { return topicId; }
    public String getTopicUuid() { return topicUuid; }
    public Subject getSubject() { return subject; }
    public Topic getParentTopic() { return parentTopic; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getDisplayOrder() { return displayOrder; }
    public boolean isArchived() { return archived; }
}
