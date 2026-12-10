CREATE TABLE sync_devices (
 device_id BIGINT NOT NULL AUTO_INCREMENT, workspace_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 device_uuid CHAR(36) NOT NULL, device_name VARCHAR(150) NOT NULL, platform VARCHAR(30) NOT NULL,
 last_seen_at DATETIME(6) NULL, is_active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), PRIMARY KEY(device_id),
 UNIQUE KEY uk_sync_device_uuid(device_uuid), KEY idx_sync_devices_user(workspace_id,user_id),
 CONSTRAINT fk_sync_device_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT fk_sync_device_user FOREIGN KEY(user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE sync_operations (
 operation_id BIGINT NOT NULL AUTO_INCREMENT, operation_uuid CHAR(36) NOT NULL, device_id BIGINT NOT NULL,
 workspace_id BIGINT NOT NULL, entity_type VARCHAR(50) NOT NULL, entity_id VARCHAR(100) NOT NULL,
 operation_type VARCHAR(20) NOT NULL, payload_json LONGTEXT NOT NULL, client_version BIGINT NOT NULL DEFAULT 1,
 server_version BIGINT NULL, operation_status VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), processed_at DATETIME(6) NULL,
 PRIMARY KEY(operation_id), UNIQUE KEY uk_sync_operation_uuid(operation_uuid), KEY idx_sync_operations_workspace(workspace_id,operation_id),
 CONSTRAINT fk_sync_operation_device FOREIGN KEY(device_id) REFERENCES sync_devices(device_id),
 CONSTRAINT fk_sync_operation_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT chk_sync_operation_type CHECK(operation_type IN ('CREATE','UPDATE','DELETE')),
 CONSTRAINT chk_sync_operation_status CHECK(operation_status IN ('RECEIVED','APPLIED','CONFLICT','REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE sync_conflicts (
 conflict_id BIGINT NOT NULL AUTO_INCREMENT, operation_id BIGINT NOT NULL, workspace_id BIGINT NOT NULL,
 entity_type VARCHAR(50) NOT NULL, entity_id VARCHAR(100) NOT NULL, local_payload LONGTEXT NOT NULL,
 server_payload LONGTEXT NULL, resolution_status VARCHAR(20) NOT NULL DEFAULT 'OPEN', resolution_choice VARCHAR(20) NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), resolved_at DATETIME(6) NULL,
 PRIMARY KEY(conflict_id), KEY idx_sync_conflicts_workspace(workspace_id,resolution_status),
 CONSTRAINT fk_sync_conflict_operation FOREIGN KEY(operation_id) REFERENCES sync_operations(operation_id) ON DELETE CASCADE,
 CONSTRAINT fk_sync_conflict_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id),
 CONSTRAINT chk_sync_conflict_status CHECK(resolution_status IN ('OPEN','RESOLVED','DISMISSED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE sync_checkpoints (
 checkpoint_id BIGINT NOT NULL AUTO_INCREMENT, device_id BIGINT NOT NULL, workspace_id BIGINT NOT NULL,
 last_pulled_operation_id BIGINT NOT NULL DEFAULT 0, updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 PRIMARY KEY(checkpoint_id), UNIQUE KEY uk_sync_checkpoint_device(device_id),
 CONSTRAINT fk_sync_checkpoint_device FOREIGN KEY(device_id) REFERENCES sync_devices(device_id) ON DELETE CASCADE,
 CONSTRAINT fk_sync_checkpoint_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
