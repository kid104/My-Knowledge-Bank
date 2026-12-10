CREATE TABLE knowledge_items (
 item_id BIGINT NOT NULL AUTO_INCREMENT, item_uuid CHAR(36) NOT NULL,
 workspace_id BIGINT NOT NULL, created_by_user_id BIGINT NOT NULL,
 title VARCHAR(255) NOT NULL, summary TEXT NULL,
 item_type VARCHAR(30) NOT NULL DEFAULT 'NOTE',
 item_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
 source_url VARCHAR(2048) NULL, cover_image_path VARCHAR(1024) NULL,
 is_favorite BOOLEAN NOT NULL DEFAULT FALSE, is_archived BOOLEAN NOT NULL DEFAULT FALSE,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 PRIMARY KEY(item_id), UNIQUE KEY uk_knowledge_items_uuid(item_uuid),
 KEY idx_knowledge_items_workspace(workspace_id,is_archived,updated_at),
 KEY idx_knowledge_items_creator(created_by_user_id), KEY idx_knowledge_items_type(workspace_id,item_type),
 CONSTRAINT fk_knowledge_items_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id) ON DELETE RESTRICT,
 CONSTRAINT fk_knowledge_items_creator FOREIGN KEY(created_by_user_id) REFERENCES users(user_id) ON DELETE RESTRICT,
 CONSTRAINT chk_knowledge_items_type CHECK(item_type IN ('NOTE','ARTICLE','BOOKMARK','QUOTE','RESOURCE','IDEA')),
 CONSTRAINT chk_knowledge_items_status CHECK(item_status IN ('ACTIVE','DRAFT'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE knowledge_contents (
 content_id BIGINT NOT NULL AUTO_INCREMENT, item_id BIGINT NOT NULL,
 content_format VARCHAR(20) NOT NULL DEFAULT 'MARKDOWN',
 content_text LONGTEXT NULL, content_json LONGTEXT NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 PRIMARY KEY(content_id), UNIQUE KEY uk_knowledge_contents_item(item_id),
 CONSTRAINT fk_knowledge_contents_item FOREIGN KEY(item_id) REFERENCES knowledge_items(item_id) ON DELETE CASCADE,
 CONSTRAINT chk_knowledge_contents_format CHECK(content_format IN ('MARKDOWN','PLAIN_TEXT','HTML','JSON'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
