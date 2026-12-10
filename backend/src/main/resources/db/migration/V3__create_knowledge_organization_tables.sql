CREATE TABLE subjects (
    subject_id BIGINT NOT NULL AUTO_INCREMENT,
    subject_uuid CHAR(36) NOT NULL,
    workspace_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT NULL,
    color VARCHAR(20) NULL,
    icon VARCHAR(100) NULL,
    display_order INT NOT NULL DEFAULT 0,
    is_archived BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (subject_id),
    UNIQUE KEY uk_subjects_uuid (subject_uuid),
    KEY idx_subjects_workspace (workspace_id, is_archived, display_order),
    KEY idx_subjects_name (workspace_id, name),

    CONSTRAINT fk_subjects_workspace
        FOREIGN KEY (workspace_id)
        REFERENCES workspaces(workspace_id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT,

    CONSTRAINT chk_subjects_display_order
        CHECK (display_order >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE topics (
    topic_id BIGINT NOT NULL AUTO_INCREMENT,
    topic_uuid CHAR(36) NOT NULL,
    subject_id BIGINT NOT NULL,
    parent_topic_id BIGINT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT NULL,
    display_order INT NOT NULL DEFAULT 0,
    is_archived BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (topic_id),
    UNIQUE KEY uk_topics_uuid (topic_uuid),
    KEY idx_topics_subject_parent (subject_id, parent_topic_id, is_archived, display_order),
    KEY idx_topics_parent (parent_topic_id),

    CONSTRAINT fk_topics_subject
        FOREIGN KEY (subject_id)
        REFERENCES subjects(subject_id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT,

    CONSTRAINT fk_topics_parent
        FOREIGN KEY (parent_topic_id)
        REFERENCES topics(topic_id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT,

    CONSTRAINT chk_topics_display_order
        CHECK (display_order >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE tags (
    tag_id BIGINT NOT NULL AUTO_INCREMENT,
    tag_uuid CHAR(36) NOT NULL,
    workspace_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    color VARCHAR(20) NULL,
    is_archived BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (tag_id),
    UNIQUE KEY uk_tags_uuid (tag_uuid),
    KEY idx_tags_workspace (workspace_id, is_archived, name),

    CONSTRAINT fk_tags_workspace
        FOREIGN KEY (workspace_id)
        REFERENCES workspaces(workspace_id)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
