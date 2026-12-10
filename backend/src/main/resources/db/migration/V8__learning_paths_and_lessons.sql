CREATE TABLE learning_paths (
  path_id BIGINT NOT NULL AUTO_INCREMENT,
  workspace_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  description TEXT NULL,
  difficulty_level VARCHAR(30) NOT NULL DEFAULT 'BEGINNER',
  estimated_minutes INT NULL,
  path_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  created_by_user_id BIGINT NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  archived_at DATETIME(6) NULL,
  PRIMARY KEY (path_id),
  KEY idx_learning_paths_workspace (workspace_id, archived_at),
  CONSTRAINT fk_learning_paths_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(workspace_id),
  CONSTRAINT fk_learning_paths_creator FOREIGN KEY (created_by_user_id) REFERENCES users(user_id),
  CONSTRAINT chk_learning_path_difficulty CHECK (difficulty_level IN ('BEGINNER','INTERMEDIATE','ADVANCED')),
  CONSTRAINT chk_learning_path_status CHECK (path_status IN ('DRAFT','PUBLISHED','ARCHIVED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE lessons (
  lesson_id BIGINT NOT NULL AUTO_INCREMENT,
  workspace_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  description TEXT NULL,
  estimated_minutes INT NULL,
  lesson_status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  created_by_user_id BIGINT NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  archived_at DATETIME(6) NULL,
  PRIMARY KEY (lesson_id),
  KEY idx_lessons_workspace (workspace_id, archived_at),
  CONSTRAINT fk_lessons_workspace FOREIGN KEY (workspace_id) REFERENCES workspaces(workspace_id),
  CONSTRAINT fk_lessons_creator FOREIGN KEY (created_by_user_id) REFERENCES users(user_id),
  CONSTRAINT chk_lesson_status CHECK (lesson_status IN ('DRAFT','PUBLISHED','ARCHIVED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE learning_path_lessons (
  path_lesson_id BIGINT NOT NULL AUTO_INCREMENT,
  path_id BIGINT NOT NULL,
  lesson_id BIGINT NOT NULL,
  sequence_order INT NOT NULL,
  is_required TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (path_lesson_id),
  UNIQUE KEY uk_path_lesson (path_id, lesson_id),
  UNIQUE KEY uk_path_order (path_id, sequence_order),
  CONSTRAINT fk_path_lessons_path FOREIGN KEY (path_id) REFERENCES learning_paths(path_id) ON DELETE CASCADE,
  CONSTRAINT fk_path_lessons_lesson FOREIGN KEY (lesson_id) REFERENCES lessons(lesson_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE lesson_content_blocks (
  block_id BIGINT NOT NULL AUTO_INCREMENT,
  lesson_id BIGINT NOT NULL,
  block_type VARCHAR(30) NOT NULL,
  title VARCHAR(200) NULL,
  content_text LONGTEXT NULL,
  content_json LONGTEXT NULL,
  sequence_order INT NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (block_id),
  KEY idx_lesson_blocks_order (lesson_id, sequence_order),
  CONSTRAINT fk_lesson_blocks_lesson FOREIGN KEY (lesson_id) REFERENCES lessons(lesson_id) ON DELETE CASCADE,
  CONSTRAINT chk_lesson_block_type CHECK (block_type IN ('TEXT','IMAGE','VIDEO','CODE','CALLOUT','EMBED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE lesson_progress (
  progress_id BIGINT NOT NULL AUTO_INCREMENT,
  lesson_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  progress_status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
  progress_percent DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  started_at DATETIME(6) NULL,
  completed_at DATETIME(6) NULL,
  last_position INT NOT NULL DEFAULT 0,
  updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (progress_id),
  UNIQUE KEY uk_lesson_progress_user (lesson_id, user_id),
  CONSTRAINT fk_lesson_progress_lesson FOREIGN KEY (lesson_id) REFERENCES lessons(lesson_id) ON DELETE CASCADE,
  CONSTRAINT fk_lesson_progress_user FOREIGN KEY (user_id) REFERENCES users(user_id),
  CONSTRAINT chk_lesson_progress_status CHECK (progress_status IN ('NOT_STARTED','IN_PROGRESS','COMPLETED')),
  CONSTRAINT chk_lesson_progress_percent CHECK (progress_percent >= 0 AND progress_percent <= 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE lesson_knowledge_items (
  lesson_knowledge_id BIGINT NOT NULL AUTO_INCREMENT,
  lesson_id BIGINT NOT NULL,
  item_id BIGINT NOT NULL,
  sequence_order INT NOT NULL DEFAULT 1,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (lesson_knowledge_id),
  UNIQUE KEY uk_lesson_knowledge_item (lesson_id, item_id),
  CONSTRAINT fk_lesson_knowledge_lesson FOREIGN KEY (lesson_id) REFERENCES lessons(lesson_id) ON DELETE CASCADE,
  CONSTRAINT fk_lesson_knowledge_item FOREIGN KEY (item_id) REFERENCES knowledge_items(item_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
