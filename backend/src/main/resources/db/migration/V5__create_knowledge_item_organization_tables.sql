CREATE TABLE knowledge_item_topics (
    item_topic_id BIGINT NOT NULL AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (item_topic_id),
    UNIQUE KEY uk_knowledge_item_topics_pair (item_id, topic_id),
    KEY idx_knowledge_item_topics_topic (topic_id),
    CONSTRAINT fk_knowledge_item_topics_item FOREIGN KEY (item_id)
        REFERENCES knowledge_items(item_id) ON DELETE CASCADE,
    CONSTRAINT fk_knowledge_item_topics_topic FOREIGN KEY (topic_id)
        REFERENCES topics(topic_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE knowledge_item_tags (
    item_tag_id BIGINT NOT NULL AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (item_tag_id),
    UNIQUE KEY uk_knowledge_item_tags_pair (item_id, tag_id),
    KEY idx_knowledge_item_tags_tag (tag_id),
    CONSTRAINT fk_knowledge_item_tags_item FOREIGN KEY (item_id)
        REFERENCES knowledge_items(item_id) ON DELETE CASCADE,
    CONSTRAINT fk_knowledge_item_tags_tag FOREIGN KEY (tag_id)
        REFERENCES tags(tag_id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
