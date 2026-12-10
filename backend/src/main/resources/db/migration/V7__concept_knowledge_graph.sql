CREATE TABLE concepts (
 concept_id BIGINT NOT NULL AUTO_INCREMENT,
 concept_uuid CHAR(36) NOT NULL,
 workspace_id BIGINT NOT NULL,
 name VARCHAR(255) NOT NULL,
 definition TEXT NULL,
 description TEXT NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 is_archived BOOLEAN NOT NULL DEFAULT FALSE,
 PRIMARY KEY(concept_id),
 UNIQUE KEY uk_concepts_uuid(concept_uuid),
 UNIQUE KEY uk_concepts_workspace_name(workspace_id,name),
 KEY idx_concepts_workspace(workspace_id,is_archived),
 CONSTRAINT fk_concepts_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE knowledge_concepts (
 knowledge_concept_id BIGINT NOT NULL AUTO_INCREMENT,
 item_id BIGINT NOT NULL,
 concept_id BIGINT NOT NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 PRIMARY KEY(knowledge_concept_id),
 UNIQUE KEY uk_knowledge_concepts_pair(item_id,concept_id),
 KEY idx_knowledge_concepts_concept(concept_id),
 CONSTRAINT fk_knowledge_concepts_item FOREIGN KEY(item_id) REFERENCES knowledge_items(item_id) ON DELETE CASCADE,
 CONSTRAINT fk_knowledge_concepts_concept FOREIGN KEY(concept_id) REFERENCES concepts(concept_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE concept_relationships (
 relationship_id BIGINT NOT NULL AUTO_INCREMENT,
 workspace_id BIGINT NOT NULL,
 from_concept_id BIGINT NOT NULL,
 to_concept_id BIGINT NOT NULL,
 relationship_type VARCHAR(30) NOT NULL,
 description VARCHAR(1000) NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 PRIMARY KEY(relationship_id),
 UNIQUE KEY uk_concept_relationships_pair(from_concept_id,to_concept_id,relationship_type),
 KEY idx_concept_relationships_workspace(workspace_id),
 CONSTRAINT fk_concept_relationships_workspace FOREIGN KEY(workspace_id) REFERENCES workspaces(workspace_id) ON DELETE RESTRICT,
 CONSTRAINT fk_concept_relationships_from FOREIGN KEY(from_concept_id) REFERENCES concepts(concept_id) ON DELETE CASCADE,
 CONSTRAINT fk_concept_relationships_to FOREIGN KEY(to_concept_id) REFERENCES concepts(concept_id) ON DELETE CASCADE,
 CONSTRAINT chk_concept_relationships_not_self CHECK(from_concept_id <> to_concept_id),
 CONSTRAINT chk_concept_relationships_type CHECK(relationship_type IN ('RELATED_TO','PART_OF','PREREQUISITE_OF','CONTRASTS_WITH','CAUSES','EXAMPLE_OF'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
