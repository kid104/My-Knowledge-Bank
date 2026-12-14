package com.example.knowledge_bank_backend.knowledge.controller;
import com.example.knowledge_bank_backend.knowledge.dto.*;
import com.example.knowledge_bank_backend.knowledge.service.KnowledgeItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
@RestController @RequestMapping("/api")
public class KnowledgeItemController {
 private final KnowledgeItemService service; private final JdbcTemplate jdbc;
 public KnowledgeItemController(KnowledgeItemService s, JdbcTemplate jdbc){service=s;this.jdbc=jdbc;}
 @GetMapping("/topics/{topicId}/knowledge-items")
 public List<Map<String,Object>> listByTopic(@PathVariable Long topicId) {
  return jdbc.queryForList("SELECT ki.item_id AS itemId, ki.workspace_id AS workspaceId, ki.created_by_user_id AS createdByUserId, ki.title, ki.summary, ki.item_type AS itemType, ki.item_status AS itemStatus, ki.source_url AS sourceUrl, ki.is_favorite AS favorite, kc.content_format AS contentFormat, kc.content_text AS contentText FROM knowledge_item_topics kit JOIN knowledge_items ki ON ki.item_id=kit.item_id LEFT JOIN knowledge_contents kc ON kc.item_id=ki.item_id JOIN topics t ON t.topic_id=kit.topic_id WHERE kit.topic_id=? AND t.is_archived=FALSE AND ki.is_archived=FALSE ORDER BY ki.updated_at DESC", topicId);
 }
 @PostMapping("/knowledge-items") @ResponseStatus(HttpStatus.CREATED)
 public KnowledgeItemResponse create(@Valid @RequestBody KnowledgeItemRequest r){return service.create(r);}
 @GetMapping("/workspaces/{workspaceId}/knowledge-items")
 public List<KnowledgeItemResponse> list(@PathVariable Long workspaceId,@RequestParam(required=false) String query){return service.list(workspaceId,query);}
 @GetMapping("/workspaces/{workspaceId}/knowledge-items/{itemId}")
 public KnowledgeItemResponse get(@PathVariable Long workspaceId,@PathVariable Long itemId){return service.get(workspaceId,itemId);}
 @PutMapping("/workspaces/{workspaceId}/knowledge-items/{itemId}")
 public KnowledgeItemResponse update(@PathVariable Long workspaceId,@PathVariable Long itemId,@Valid @RequestBody KnowledgeItemRequest r){return service.update(workspaceId,itemId,r);}
 @DeleteMapping("/workspaces/{workspaceId}/knowledge-items/{itemId}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void archive(@PathVariable Long workspaceId,@PathVariable Long itemId){service.archive(workspaceId,itemId);}
}
