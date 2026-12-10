CREATE TABLE IF NOT EXISTS stored_files (
    file_id BIGINT NOT NULL AUTO_INCREMENT,
    workspace_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    uploaded_by_user_id BIGINT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL,
    relative_path VARCHAR(700) NOT NULL,
    content_type VARCHAR(150) NOT NULL,
    file_size BIGINT NOT NULL,
    checksum_sha256 CHAR(64) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (file_id),
    KEY idx_stored_files_item (workspace_id, item_id),
    CONSTRAINT fk_stored_files_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(workspace_id),
    CONSTRAINT fk_stored_files_item FOREIGN KEY (item_id) REFERENCES knowledge_items(item_id),
    CONSTRAINT fk_stored_files_user FOREIGN KEY (uploaded_by_user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_knowledge_items_workspace_status
    ON knowledge_items(workspace_id, item_status);
