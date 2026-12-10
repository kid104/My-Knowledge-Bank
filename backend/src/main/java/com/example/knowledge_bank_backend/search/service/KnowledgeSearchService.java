package com.example.knowledge_bank_backend.search.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class KnowledgeSearchService {
    private final JdbcTemplate jdbc;
    public KnowledgeSearchService(JdbcTemplate jdbc) { this.jdbc=jdbc; }

    public List<Map<String,Object>> search(long workspaceId,String query,int requestedLimit) {
        if(query==null || query.isBlank()) throw new IllegalArgumentException("Search query cannot be empty.");
        int limit=Math.max(1,Math.min(requestedLimit,100));
        String pattern="%"+query.trim().toLowerCase()+"%";
        return jdbc.queryForList(
            "SELECT item_id,workspace_id,title,summary,item_type,item_status,created_at,updated_at " +
            "FROM knowledge_items WHERE workspace_id=? AND (LOWER(title) LIKE ? OR LOWER(COALESCE(summary,'')) LIKE ?) " +
            "AND is_archived = 0 ORDER BY CASE WHEN LOWER(title)=? THEN 0 WHEN LOWER(title) LIKE ? THEN 1 ELSE 2 END, updated_at DESC LIMIT ?",
            workspaceId,pattern,pattern,query.trim().toLowerCase(),query.trim().toLowerCase()+"%",limit);
    }
}
