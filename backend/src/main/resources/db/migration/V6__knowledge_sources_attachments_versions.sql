CREATE TABLE knowledge_sources (
 source_id BIGINT NOT NULL AUTO_INCREMENT,
 item_id BIGINT NOT NULL,
 source_type VARCHAR(30) NOT NULL DEFAULT 'URL',
 title VARCHAR(255) NOT NULL,
 url VARCHAR(2048) NULL,
 author VARCHAR(255) NULL,
 publisher VARCHAR(255) NULL,
 published_at DATE NULL,
 accessed_at DATETIME(6) NULL,
 citation_text TEXT NULL,
 notes TEXT NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 PRIMARY KEY(source_id),
 KEY idx_knowledge_sources_item(item_id),
 CONSTRAINT fk_knowledge_sources_item FOREIGN KEY(item_id) REFERENCES knowledge_items(item_id) ON DELETE CASCADE,
 CONSTRAINT chk_knowledge_sources_type CHECK(source_type IN ('URL','BOOK','JOURNAL','VIDEO','PODCAST','DOCUMENT','OTHER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE knowledge_attachments (
 attachment_id BIGINT NOT NULL AUTO_INCREMENT,
 item_id BIGINT NOT NULL,
 original_file_name VARCHAR(255) NOT NULL,
 stored_file_name VARCHAR(255) NOT NULL,
 mime_type VARCHAR(150) NULL,
 file_size_bytes BIGINT NOT NULL DEFAULT 0,
 storage_path VARCHAR(1024) NOT NULL,
 checksum_sha256 CHAR(64) NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 PRIMARY KEY(attachment_id),
 KEY idx_knowledge_attachments_item(item_id),
 CONSTRAINT fk_knowledge_attachments_item FOREIGN KEY(item_id) REFERENCES knowledge_items(item_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE knowledge_item_versions (
 version_id BIGINT NOT NULL AUTO_INCREMENT,
 item_id BIGINT NOT NULL,
 version_number INT NOT NULL,
 title VARCHAR(255) NOT NULL,
 summary TEXT NULL,
 item_type VARCHAR(30) NOT NULL,
 item_status VARCHAR(20) NOT NULL,
 content_format VARCHAR(20) NULL,
 content_text LONGTEXT NULL,
 content_json LONGTEXT NULL,
 changed_by_user_id BIGINT NULL,
 change_note VARCHAR(1000) NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 PRIMARY KEY(version_id),
 UNIQUE KEY uk_knowledge_item_versions_number(item_id,version_number),
 KEY idx_knowledge_item_versions_item(item_id,created_at),
 CONSTRAINT fk_knowledge_item_versions_item FOREIGN KEY(item_id) REFERENCES knowledge_items(item_id) ON DELETE CASCADE,
 CONSTRAINT fk_knowledge_item_versions_user FOREIGN KEY(changed_by_user_id) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
