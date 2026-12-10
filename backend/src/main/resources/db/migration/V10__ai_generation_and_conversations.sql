CREATE TABLE ai_generations (
 generation_id BIGINT NOT NULL AUTO_INCREMENT, workspace_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 generation_type VARCHAR(40) NOT NULL, prompt_text LONGTEXT NOT NULL, input_text LONGTEXT NULL,
 provider VARCHAR(30) NOT NULL DEFAULT 'OLLAMA', model_name VARCHAR(100) NOT NULL DEFAULT 'qwen3:4b',
 status VARCHAR(20) NOT NULL DEFAULT 'PENDING', generated_title VARCHAR(255) NULL,
 generated_content LONGTEXT NULL, error_message TEXT NULL, approved_item_id BIGINT NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 PRIMARY KEY(generation_id), KEY idx_ai_generations_workspace(workspace_id,status,created_at),
 CONSTRAINT fk_ai_generation_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT fk_ai_generation_user FOREIGN KEY(user_id) REFERENCES users(user_id),
 CONSTRAINT fk_ai_generation_item FOREIGN KEY(approved_item_id) REFERENCES knowledge_items(item_id),
 CONSTRAINT chk_ai_generation_status CHECK(status IN ('PENDING','APPROVED','REJECTED','FAILED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE ai_generation_sources (
 id BIGINT NOT NULL AUTO_INCREMENT, generation_id BIGINT NOT NULL, item_id BIGINT NOT NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), PRIMARY KEY(id), UNIQUE KEY uk_ai_generation_source(generation_id,item_id),
 CONSTRAINT fk_ai_source_generation FOREIGN KEY(generation_id) REFERENCES ai_generations(generation_id) ON DELETE CASCADE,
 CONSTRAINT fk_ai_source_item FOREIGN KEY(item_id) REFERENCES knowledge_items(item_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE ai_conversations (
 conversation_id BIGINT NOT NULL AUTO_INCREMENT, workspace_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 title VARCHAR(255) NOT NULL DEFAULT 'New conversation', is_archived BOOLEAN NOT NULL DEFAULT FALSE,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 PRIMARY KEY(conversation_id), KEY idx_ai_conversations_user(workspace_id,user_id,updated_at),
 CONSTRAINT fk_ai_conversation_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT fk_ai_conversation_user FOREIGN KEY(user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE ai_messages (
 message_id BIGINT NOT NULL AUTO_INCREMENT, conversation_id BIGINT NOT NULL, role VARCHAR(20) NOT NULL,
 message_text LONGTEXT NOT NULL, created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 PRIMARY KEY(message_id), KEY idx_ai_messages_conversation(conversation_id,message_id),
 CONSTRAINT fk_ai_message_conversation FOREIGN KEY(conversation_id) REFERENCES ai_conversations(conversation_id) ON DELETE CASCADE,
 CONSTRAINT chk_ai_message_role CHECK(role IN ('USER','ASSISTANT','SYSTEM'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE ai_processing_jobs (
 job_id BIGINT NOT NULL AUTO_INCREMENT, generation_id BIGINT NULL, workspace_id BIGINT NOT NULL,
 job_type VARCHAR(40) NOT NULL, job_status VARCHAR(20) NOT NULL DEFAULT 'QUEUED', attempts INT NOT NULL DEFAULT 0,
 last_error TEXT NULL, created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 PRIMARY KEY(job_id), KEY idx_ai_jobs_status(job_status,created_at),
 CONSTRAINT fk_ai_job_generation FOREIGN KEY(generation_id) REFERENCES ai_generations(generation_id) ON DELETE SET NULL,
 CONSTRAINT fk_ai_job_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT chk_ai_job_status CHECK(job_status IN ('QUEUED','RUNNING','COMPLETED','FAILED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE ai_usage_logs (
 usage_id BIGINT NOT NULL AUTO_INCREMENT, workspace_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 provider VARCHAR(30) NOT NULL, model_name VARCHAR(100) NOT NULL, operation VARCHAR(50) NOT NULL,
 input_characters INT NOT NULL DEFAULT 0, output_characters INT NOT NULL DEFAULT 0,
 duration_ms BIGINT NULL, succeeded BOOLEAN NOT NULL DEFAULT TRUE, created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 PRIMARY KEY(usage_id), KEY idx_ai_usage_workspace(workspace_id,created_at),
 CONSTRAINT fk_ai_usage_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT fk_ai_usage_user FOREIGN KEY(user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
