package com.example.knowledge_bank_backend.organization.repository;

import com.example.knowledge_bank_backend.organization.dto.AssignedTagResponse;
import com.example.knowledge_bank_backend.organization.dto.AssignedTopicResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class KnowledgeItemOrganizationRepository {
    private final JdbcTemplate jdbc;

    public KnowledgeItemOrganizationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public boolean activeItemBelongsToWorkspace(Long itemId, Long workspaceId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM knowledge_items WHERE item_id=? AND workspace_id=? AND is_archived=FALSE",
                Integer.class, itemId, workspaceId);
        return count != null && count > 0;
    }

    public boolean activeTopicBelongsToWorkspace(Long topicId, Long workspaceId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM topics t JOIN subjects s ON s.subject_id=t.subject_id " +
                "WHERE t.topic_id=? AND s.workspace_id=? AND t.is_archived=FALSE AND s.is_archived=FALSE",
                Integer.class, topicId, workspaceId);
        return count != null && count > 0;
    }

    public boolean activeTagBelongsToWorkspace(Long tagId, Long workspaceId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tags WHERE tag_id=? AND workspace_id=? AND is_archived=FALSE",
                Integer.class, tagId, workspaceId);
        return count != null && count > 0;
    }

    public List<AssignedTopicResponse> findTopics(Long itemId) {
        return jdbc.query(
                "SELECT t.topic_id, t.subject_id, t.name AS topic_name, s.name AS subject_name " +
                "FROM knowledge_item_topics kit JOIN topics t ON t.topic_id=kit.topic_id " +
                "JOIN subjects s ON s.subject_id=t.subject_id WHERE kit.item_id=? " +
                "AND t.is_archived=FALSE AND s.is_archived=FALSE ORDER BY s.name, t.name",
                (rs, row) -> new AssignedTopicResponse(
                        rs.getLong("topic_id"), rs.getLong("subject_id"),
                        rs.getString("topic_name"), rs.getString("subject_name")), itemId);
    }

    public List<AssignedTagResponse> findTags(Long itemId) {
        return jdbc.query(
                "SELECT t.tag_id, t.name, t.color FROM knowledge_item_tags kit " +
                "JOIN tags t ON t.tag_id=kit.tag_id WHERE kit.item_id=? AND t.is_archived=FALSE ORDER BY t.name",
                (rs, row) -> new AssignedTagResponse(
                        rs.getLong("tag_id"), rs.getString("name"), rs.getString("color")), itemId);
    }

    public void removeTopics(Long itemId) {
        jdbc.update("DELETE FROM knowledge_item_topics WHERE item_id=?", itemId);
    }

    public void addTopic(Long itemId, Long topicId) {
        jdbc.update("INSERT INTO knowledge_item_topics(item_id, topic_id) VALUES (?, ?)", itemId, topicId);
    }

    public void removeTags(Long itemId) {
        jdbc.update("DELETE FROM knowledge_item_tags WHERE item_id=?", itemId);
    }

    public void addTag(Long itemId, Long tagId) {
        jdbc.update("INSERT INTO knowledge_item_tags(item_id, tag_id) VALUES (?, ?)", itemId, tagId);
    }
}
