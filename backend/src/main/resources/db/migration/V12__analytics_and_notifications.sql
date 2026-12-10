CREATE TABLE study_sessions (
 session_id BIGINT NOT NULL AUTO_INCREMENT, workspace_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 session_type VARCHAR(30) NOT NULL, related_entity_id BIGINT NULL, started_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 ended_at DATETIME(6) NULL, duration_seconds INT NULL, notes VARCHAR(500) NULL,
 PRIMARY KEY(session_id), KEY idx_study_sessions_user(workspace_id,user_id,started_at),
 CONSTRAINT fk_study_session_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT fk_study_session_user FOREIGN KEY(user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE daily_activity (
 activity_id BIGINT NOT NULL AUTO_INCREMENT, workspace_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 activity_date DATE NOT NULL, minutes_studied INT NOT NULL DEFAULT 0, items_created INT NOT NULL DEFAULT 0,
 lessons_completed INT NOT NULL DEFAULT 0, cards_reviewed INT NOT NULL DEFAULT 0,
 PRIMARY KEY(activity_id), UNIQUE KEY uk_daily_activity_user(workspace_id,user_id,activity_date),
 CONSTRAINT fk_daily_activity_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT fk_daily_activity_user FOREIGN KEY(user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE study_goals (
 goal_id BIGINT NOT NULL AUTO_INCREMENT, workspace_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 goal_type VARCHAR(30) NOT NULL, target_value INT NOT NULL, period_type VARCHAR(20) NOT NULL DEFAULT 'DAILY',
 is_active BOOLEAN NOT NULL DEFAULT TRUE, created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 PRIMARY KEY(goal_id), KEY idx_study_goals_user(workspace_id,user_id,is_active),
 CONSTRAINT fk_study_goal_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT fk_study_goal_user FOREIGN KEY(user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE notifications (
 notification_id BIGINT NOT NULL AUTO_INCREMENT, workspace_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 notification_type VARCHAR(40) NOT NULL, title VARCHAR(200) NOT NULL, message_text TEXT NOT NULL,
 related_entity_type VARCHAR(50) NULL, related_entity_id BIGINT NULL, is_read BOOLEAN NOT NULL DEFAULT FALSE,
 expires_at DATETIME(6) NULL, created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), read_at DATETIME(6) NULL,
 PRIMARY KEY(notification_id), KEY idx_notifications_user(workspace_id,user_id,is_read,created_at),
 CONSTRAINT fk_notification_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT fk_notification_user FOREIGN KEY(user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
